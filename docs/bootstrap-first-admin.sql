-- Bootstrap: run AFTER creating your Supabase project and running migrations.
-- Replace placeholders before executing.

-- 1) Create the group
INSERT INTO rfa_groups (id, name, created_by)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'Le Amiche',
    NULL  -- set to auth user UUID after first signup if desired
);

-- 2) After Jacopo signs up via Supabase Auth, find his user id:
--    SELECT id, email FROM auth.users;
-- Then add as admin:
/*
INSERT INTO rfa_group_members (group_id, user_id, role, display_name)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    '<JACOPO_AUTH_USER_UUID>',
    'admin',
    'Jacopo'
);
*/

-- 3) Create first invite link manually (optional, if app admin not ready):
/*
INSERT INTO rfa_invite_links (group_id, token, created_by, expires_at, max_uses)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'REPLACE_WITH_SECURE_TOKEN',
    '<JACOPO_AUTH_USER_UUID>',
    now() + interval '48 hours',
    NULL
);
*/
