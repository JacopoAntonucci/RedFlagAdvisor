-- Red Flag Advisor — initial schema (rfa_ prefixed tables)

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE TYPE rfa_member_role AS ENUM ('admin', 'member');
CREATE TYPE rfa_signal_type AS ENUM ('red', 'yellow', 'green');
CREATE TYPE rfa_tag_category AS ENUM ('physical', 'red_flag', 'green_flag');

CREATE TABLE rfa_groups (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    created_by UUID REFERENCES auth.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE rfa_group_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id UUID NOT NULL REFERENCES rfa_groups(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    role rfa_member_role NOT NULL DEFAULT 'member',
    display_name TEXT,
    joined_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    is_active BOOLEAN NOT NULL DEFAULT true,
    UNIQUE (group_id, user_id)
);

CREATE TABLE rfa_invite_links (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id UUID NOT NULL REFERENCES rfa_groups(id) ON DELETE CASCADE,
    token TEXT NOT NULL UNIQUE,
    created_by UUID NOT NULL REFERENCES auth.users(id),
    expires_at TIMESTAMPTZ NOT NULL,
    max_uses INT,
    uses_count INT NOT NULL DEFAULT 0,
    is_revoked BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE rfa_persons (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id UUID NOT NULL REFERENCES rfa_groups(id) ON DELETE CASCADE,
    logged_by UUID NOT NULL REFERENCES auth.users(id),
    nickname TEXT NOT NULL,
    profession TEXT,
    physical_tags TEXT[] NOT NULL DEFAULT '{}',
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    signal rfa_signal_type NOT NULL,
    red_flags TEXT[] NOT NULL DEFAULT '{}',
    green_flags TEXT[] NOT NULL DEFAULT '{}',
    notes TEXT,
    date_of_encounter DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    is_deleted BOOLEAN NOT NULL DEFAULT false
);

CREATE TABLE rfa_tag_presets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    group_id UUID REFERENCES rfa_groups(id) ON DELETE CASCADE,
    category rfa_tag_category NOT NULL,
    label TEXT NOT NULL,
    UNIQUE NULLS NOT DISTINCT (group_id, category, label)
);

CREATE INDEX idx_rfa_persons_group_active ON rfa_persons (group_id, is_deleted);
CREATE INDEX idx_rfa_persons_nickname_trgm ON rfa_persons USING gin (nickname gin_trgm_ops);
CREATE INDEX idx_rfa_persons_profession_trgm ON rfa_persons USING gin (profession gin_trgm_ops);
CREATE INDEX idx_rfa_persons_notes_trgm ON rfa_persons USING gin (notes gin_trgm_ops);
CREATE INDEX idx_rfa_group_members_user ON rfa_group_members (user_id, is_active);

CREATE OR REPLACE FUNCTION rfa_set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER rfa_persons_updated_at
    BEFORE UPDATE ON rfa_persons
    FOR EACH ROW
    EXECUTE FUNCTION rfa_set_updated_at();

-- Helper: current user's active group id (single-group MVP)
CREATE OR REPLACE FUNCTION rfa_current_group_id()
RETURNS UUID
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT group_id
    FROM rfa_group_members
    WHERE user_id = auth.uid()
      AND is_active = true
    LIMIT 1;
$$;

CREATE OR REPLACE FUNCTION rfa_is_group_admin(p_group_id UUID)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = public
AS $$
    SELECT EXISTS (
        SELECT 1 FROM rfa_group_members
        WHERE group_id = p_group_id
          AND user_id = auth.uid()
          AND role = 'admin'
          AND is_active = true
    );
$$;

-- Validate invite token (callable before auth for registration flow)
CREATE OR REPLACE FUNCTION validate_invite_token(invite_token TEXT)
RETURNS TABLE (
    is_valid BOOLEAN,
    group_id UUID,
    group_name TEXT
)
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_link rfa_invite_links%ROWTYPE;
    v_group rfa_groups%ROWTYPE;
BEGIN
    SELECT * INTO v_link FROM rfa_invite_links WHERE token = invite_token;
    IF NOT FOUND THEN
        RETURN QUERY SELECT false, NULL::UUID, NULL::TEXT;
        RETURN;
    END IF;
    IF v_link.is_revoked OR v_link.expires_at < now() THEN
        RETURN QUERY SELECT false, NULL::UUID, NULL::TEXT;
        RETURN;
    END IF;
    IF v_link.max_uses IS NOT NULL AND v_link.uses_count >= v_link.max_uses THEN
        RETURN QUERY SELECT false, NULL::UUID, NULL::TEXT;
        RETURN;
    END IF;
    SELECT * INTO v_group FROM rfa_groups WHERE id = v_link.group_id;
    RETURN QUERY SELECT true, v_group.id, v_group.name;
END;
$$;

-- Accept invite after signup/login
CREATE OR REPLACE FUNCTION accept_invite(invite_token TEXT)
RETURNS UUID
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = public
AS $$
DECLARE
    v_link rfa_invite_links%ROWTYPE;
    v_member_id UUID;
BEGIN
    IF auth.uid() IS NULL THEN
        RAISE EXCEPTION 'Not authenticated';
    END IF;

    SELECT * INTO v_link FROM rfa_invite_links WHERE token = invite_token FOR UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Invalid invite token';
    END IF;
    IF v_link.is_revoked OR v_link.expires_at < now() THEN
        RAISE EXCEPTION 'Invite expired or revoked';
    END IF;
    IF v_link.max_uses IS NOT NULL AND v_link.uses_count >= v_link.max_uses THEN
        RAISE EXCEPTION 'Invite already used';
    END IF;

    INSERT INTO rfa_group_members (group_id, user_id, role)
    VALUES (v_link.group_id, auth.uid(), 'member')
    ON CONFLICT (group_id, user_id)
    DO UPDATE SET is_active = true, joined_at = now()
    RETURNING id INTO v_member_id;

    UPDATE rfa_invite_links
    SET uses_count = uses_count + 1
    WHERE id = v_link.id;

    RETURN v_member_id;
END;
$$;

-- Seed global tag presets (PRD OQ-2)
INSERT INTO rfa_tag_presets (group_id, category, label) VALUES
(NULL, 'physical', 'Stempiato'), (NULL, 'physical', 'Calvo'), (NULL, 'physical', 'Spettinato'),
(NULL, 'physical', 'Alto'), (NULL, 'physical', 'Basso'), (NULL, 'physical', 'Robusto'),
(NULL, 'physical', 'Magro'), (NULL, 'physical', 'Muscoloso'), (NULL, 'physical', 'Barbuto'),
(NULL, 'physical', 'Con baffi'), (NULL, 'physical', 'Occhi chiari'), (NULL, 'physical', 'Occhi scuri'),
(NULL, 'physical', 'Capelli ricci'), (NULL, 'physical', 'Capelli lisci'), (NULL, 'physical', 'Capelli lunghi'),
(NULL, 'physical', 'Occhiali'), (NULL, 'physical', 'Tatuato'), (NULL, 'physical', 'Piercing'),
(NULL, 'red_flag', 'Love bombing'), (NULL, 'red_flag', 'Ghosting'),
(NULL, 'red_flag', 'Gelosia eccessiva'), (NULL, 'red_flag', 'Parla solo di sé'),
(NULL, 'red_flag', 'Non vuole etichette'), (NULL, 'red_flag', 'Controlla il telefono'),
(NULL, 'red_flag', 'Ex ovunque'), (NULL, 'red_flag', 'Bugiardo'),
(NULL, 'red_flag', 'Aggressivo'), (NULL, 'red_flag', 'Mammone'),
(NULL, 'red_flag', 'Avaro'), (NULL, 'red_flag', 'Immaturo'),
(NULL, 'red_flag', 'Machista'), (NULL, 'red_flag', 'Poco igienico'),
(NULL, 'red_flag', 'Dipendente / Clingy'), (NULL, 'red_flag', 'Sparisce e riappare'),
(NULL, 'green_flag', 'Ascolta'), (NULL, 'green_flag', 'Rispettoso'),
(NULL, 'green_flag', 'Divertente'), (NULL, 'green_flag', 'Affidabile'),
(NULL, 'green_flag', 'Premuroso'), (NULL, 'green_flag', 'Comunicativo'),
(NULL, 'green_flag', 'Indipendente'), (NULL, 'green_flag', 'Ambizioso'),
(NULL, 'green_flag', 'Empatico'), (NULL, 'green_flag', 'Puntuale'),
(NULL, 'green_flag', 'Generoso'), (NULL, 'green_flag', 'Onesto'),
(NULL, 'green_flag', 'Maturo'), (NULL, 'green_flag', 'Presente');

-- RLS
ALTER TABLE rfa_groups ENABLE ROW LEVEL SECURITY;
ALTER TABLE rfa_group_members ENABLE ROW LEVEL SECURITY;
ALTER TABLE rfa_invite_links ENABLE ROW LEVEL SECURITY;
ALTER TABLE rfa_persons ENABLE ROW LEVEL SECURITY;
ALTER TABLE rfa_tag_presets ENABLE ROW LEVEL SECURITY;

CREATE POLICY rfa_groups_select ON rfa_groups FOR SELECT
    USING (id = rfa_current_group_id());

CREATE POLICY rfa_group_members_select ON rfa_group_members FOR SELECT
    USING (group_id = rfa_current_group_id());

CREATE POLICY rfa_group_members_update_own ON rfa_group_members FOR UPDATE
    USING (user_id = auth.uid() AND group_id = rfa_current_group_id())
    WITH CHECK (user_id = auth.uid() AND group_id = rfa_current_group_id());

CREATE POLICY rfa_group_members_admin_update ON rfa_group_members FOR UPDATE
    USING (rfa_is_group_admin(group_id))
    WITH CHECK (rfa_is_group_admin(group_id));

CREATE POLICY rfa_persons_select ON rfa_persons FOR SELECT
    USING (group_id = rfa_current_group_id() AND NOT is_deleted);

CREATE POLICY rfa_persons_insert ON rfa_persons FOR INSERT
    WITH CHECK (
        group_id = rfa_current_group_id()
        AND logged_by = auth.uid()
    );

CREATE POLICY rfa_persons_update_own ON rfa_persons FOR UPDATE
    USING (
        group_id = rfa_current_group_id()
        AND (logged_by = auth.uid() OR rfa_is_group_admin(group_id))
    );

CREATE POLICY rfa_invite_links_admin_all ON rfa_invite_links FOR ALL
    USING (rfa_is_group_admin(group_id))
    WITH CHECK (rfa_is_group_admin(group_id));

CREATE POLICY rfa_tag_presets_select ON rfa_tag_presets FOR SELECT
    USING (group_id IS NULL OR group_id = rfa_current_group_id());

GRANT EXECUTE ON FUNCTION validate_invite_token(TEXT) TO anon, authenticated;
GRANT EXECUTE ON FUNCTION accept_invite(TEXT) TO authenticated;
