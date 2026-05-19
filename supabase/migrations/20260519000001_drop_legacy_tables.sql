-- Run ONLY if you previously applied the migration without rfa_ prefix.
-- Drops legacy objects before re-running 20260519000000_initial_schema.sql

DROP POLICY IF EXISTS tag_presets_select ON tag_presets;
DROP POLICY IF EXISTS invite_links_admin_all ON invite_links;
DROP POLICY IF EXISTS persons_update_own ON persons;
DROP POLICY IF EXISTS persons_insert ON persons;
DROP POLICY IF EXISTS persons_select ON persons;
DROP POLICY IF EXISTS group_members_admin_update ON group_members;
DROP POLICY IF EXISTS group_members_update_own ON group_members;
DROP POLICY IF EXISTS group_members_select ON group_members;
DROP POLICY IF EXISTS groups_select ON groups;

DROP TRIGGER IF EXISTS persons_updated_at ON persons;
DROP FUNCTION IF EXISTS accept_invite(TEXT);
DROP FUNCTION IF EXISTS validate_invite_token(TEXT);
DROP FUNCTION IF EXISTS is_group_admin(UUID);
DROP FUNCTION IF EXISTS current_group_id();
DROP FUNCTION IF EXISTS set_updated_at();

DROP TABLE IF EXISTS tag_presets CASCADE;
DROP TABLE IF EXISTS persons CASCADE;
DROP TABLE IF EXISTS invite_links CASCADE;
DROP TABLE IF EXISTS group_members CASCADE;
DROP TABLE IF EXISTS groups CASCADE;

DROP TYPE IF EXISTS tag_category;
DROP TYPE IF EXISTS signal_type;
DROP TYPE IF EXISTS member_role;
