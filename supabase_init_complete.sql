-- ═══════════════════════════════════════════════════════════════════════
-- SCRIPT SQL COMPLET — Supabase Setup pour MIVAL/UNILI-RDC
-- Projet : obkefuupgsdjxsvkypms
-- A executer dans : Supabase Dashboard > SQL Editor > New Query
-- ═══════════════════════════════════════════════════════════════════════
-- Ce script est IDEMPOTENT : il peut etre re-execute sans erreur.
-- ═══════════════════════════════════════════════════════════════════════

-- ═══════════════════════════════════════════════════════
-- 1. TABLE: users
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS users (
    id                  TEXT PRIMARY KEY,
    email               TEXT NOT NULL DEFAULT '',
    display_name        TEXT NOT NULL DEFAULT '',
    photo_url           TEXT NOT NULL DEFAULT '',
    password_hash       TEXT NOT NULL DEFAULT '',
    role                TEXT NOT NULL DEFAULT 'MEMBER',
    membership_status   TEXT NOT NULL DEFAULT 'NOT_SUBMITTED',
    created_at          BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE users ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "users_select_all" ON users;
CREATE POLICY "users_select_all" ON users
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "users_insert_own" ON users;
CREATE POLICY "users_insert_own" ON users
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "users_update_own" ON users;
CREATE POLICY "users_update_own" ON users
    FOR UPDATE USING (true);

-- ═══════════════════════════════════════════════════════
-- 2. TABLE: activities
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS activities (
    id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    title       TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    date        TEXT NOT NULL DEFAULT '',
    location    TEXT NOT NULL DEFAULT '',
    category    TEXT NOT NULL DEFAULT '',
    photo_urls  JSONB NOT NULL DEFAULT '[]'::JSONB,
    created_at  BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE activities ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "activities_select_all" ON activities;
CREATE POLICY "activities_select_all" ON activities
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "activities_insert_auth" ON activities;
CREATE POLICY "activities_insert_auth" ON activities
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "activities_update_auth" ON activities;
CREATE POLICY "activities_update_auth" ON activities
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "activities_delete_auth" ON activities;
CREATE POLICY "activities_delete_auth" ON activities
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 3. TABLE: events
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS events (
    id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    title       TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    date        TEXT NOT NULL DEFAULT '',
    location    TEXT NOT NULL DEFAULT '',
    photo_urls  JSONB NOT NULL DEFAULT '[]'::JSONB,
    video_urls  JSONB NOT NULL DEFAULT '[]'::JSONB,
    created_at  BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE events ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "events_select_all" ON events;
CREATE POLICY "events_select_all" ON events
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "events_insert_auth" ON events;
CREATE POLICY "events_insert_auth" ON events
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "events_update_auth" ON events;
CREATE POLICY "events_update_auth" ON events
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "events_delete_auth" ON events;
CREATE POLICY "events_delete_auth" ON events
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 4. TABLE: documents
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS documents (
    id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    title       TEXT NOT NULL DEFAULT '',
    type        TEXT NOT NULL DEFAULT '',
    category    TEXT NOT NULL DEFAULT 'OTHER',
    description TEXT NOT NULL DEFAULT '',
    file_url    TEXT NOT NULL DEFAULT '',
    file_size   TEXT NOT NULL DEFAULT '',
    created_at  BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE documents ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "documents_select_all" ON documents;
CREATE POLICY "documents_select_all" ON documents
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "documents_insert_auth" ON documents;
CREATE POLICY "documents_insert_auth" ON documents
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "documents_update_auth" ON documents;
CREATE POLICY "documents_update_auth" ON documents
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "documents_delete_auth" ON documents;
CREATE POLICY "documents_delete_auth" ON documents
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 5. TABLE: gallery
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS gallery (
    id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    title       TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url   TEXT NOT NULL DEFAULT '',
    video_url   TEXT NOT NULL DEFAULT '',
    type        TEXT NOT NULL DEFAULT 'image',
    category    TEXT NOT NULL DEFAULT '',
    album_id    TEXT NOT NULL DEFAULT '',
    created_at  BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE gallery ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "gallery_select_all" ON gallery;
CREATE POLICY "gallery_select_all" ON gallery
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "gallery_insert_auth" ON gallery;
CREATE POLICY "gallery_insert_auth" ON gallery
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "gallery_update_auth" ON gallery;
CREATE POLICY "gallery_update_auth" ON gallery
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "gallery_delete_auth" ON gallery;
CREATE POLICY "gallery_delete_auth" ON gallery
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 6. TABLE: membership_requests
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS membership_requests (
    id                TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    user_id           TEXT NOT NULL DEFAULT '',
    lastname          TEXT NOT NULL DEFAULT '',
    postname          TEXT NOT NULL DEFAULT '',
    firstname         TEXT NOT NULL DEFAULT '',
    gender            TEXT NOT NULL DEFAULT '',
    department        TEXT NOT NULL DEFAULT '',
    edition           TEXT NOT NULL DEFAULT '',
    address           TEXT NOT NULL DEFAULT '',
    phone             TEXT NOT NULL DEFAULT '',
    email             TEXT NOT NULL DEFAULT '',
    photo_url         TEXT NOT NULL DEFAULT '',
    accepted_statutes BOOLEAN NOT NULL DEFAULT FALSE,
    accepted_roi      BOOLEAN NOT NULL DEFAULT FALSE,
    accepted_values   BOOLEAN NOT NULL DEFAULT FALSE,
    status            TEXT NOT NULL DEFAULT 'PENDING',
    admin_comment     TEXT NOT NULL DEFAULT '',
    reviewed_at       BIGINT NOT NULL DEFAULT 0,
    reviewed_by       TEXT NOT NULL DEFAULT '',
    created_at        BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

-- Migration : ajouter les nouvelles colonnes si la table existait deja
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS user_id TEXT NOT NULL DEFAULT '';
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS department TEXT NOT NULL DEFAULT '';
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS edition TEXT NOT NULL DEFAULT '';

ALTER TABLE membership_requests ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "membership_select_all" ON membership_requests;
CREATE POLICY "membership_select_all" ON membership_requests
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "membership_insert_auth" ON membership_requests;
CREATE POLICY "membership_insert_auth" ON membership_requests
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "membership_update_auth" ON membership_requests;
CREATE POLICY "membership_update_auth" ON membership_requests
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "membership_delete_auth" ON membership_requests;
CREATE POLICY "membership_delete_auth" ON membership_requests
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 7. TABLE: organization
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS organization (
    id            TEXT PRIMARY KEY DEFAULT '1',
    name          TEXT NOT NULL DEFAULT '',
    mission       TEXT NOT NULL DEFAULT '',
    vision        TEXT NOT NULL DEFAULT '',
    objectives    TEXT NOT NULL DEFAULT '',
    address       TEXT NOT NULL DEFAULT '',
    phone         TEXT NOT NULL DEFAULT '',
    email         TEXT NOT NULL DEFAULT '',
    website       TEXT NOT NULL DEFAULT '',
    history       TEXT NOT NULL DEFAULT '',
    logo_url      TEXT NOT NULL DEFAULT '',
    founded_date  TEXT NOT NULL DEFAULT '',
    last_modified BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE organization ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "organization_select_all" ON organization;
CREATE POLICY "organization_select_all" ON organization
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "organization_insert_auth" ON organization;
CREATE POLICY "organization_insert_auth" ON organization
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "organization_update_auth" ON organization;
CREATE POLICY "organization_update_auth" ON organization
    FOR UPDATE USING (true);

-- ═══════════════════════════════════════════════════════
-- 8. TABLE: team_members
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS team_members (
    id         TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    firstname  TEXT NOT NULL DEFAULT '',
    lastname   TEXT NOT NULL DEFAULT '',
    position   TEXT NOT NULL DEFAULT '',
    email      TEXT NOT NULL DEFAULT '',
    phone      TEXT NOT NULL DEFAULT '',
    photo_url  TEXT NOT NULL DEFAULT '',
    bio        TEXT NOT NULL DEFAULT '',
    department TEXT NOT NULL DEFAULT '',
    created_at BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE team_members ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "team_members_select_all" ON team_members;
CREATE POLICY "team_members_select_all" ON team_members
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "team_members_insert_auth" ON team_members;
CREATE POLICY "team_members_insert_auth" ON team_members
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "team_members_update_auth" ON team_members;
CREATE POLICY "team_members_update_auth" ON team_members
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "team_members_delete_auth" ON team_members;
CREATE POLICY "team_members_delete_auth" ON team_members
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 9. TABLE: audit_logs
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS audit_logs (
    id        TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    user_id   TEXT NOT NULL DEFAULT '',
    user_name TEXT NOT NULL DEFAULT '',
    action    TEXT NOT NULL DEFAULT 'LOGIN',
    details   TEXT NOT NULL DEFAULT '',
    "timestamp" BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "audit_logs_select_all" ON audit_logs;
CREATE POLICY "audit_logs_select_all" ON audit_logs
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "audit_logs_insert_auth" ON audit_logs;
CREATE POLICY "audit_logs_insert_auth" ON audit_logs
    FOR INSERT WITH CHECK (true);

-- ═══════════════════════════════════════════════════════
-- 10. TABLE: membership_history
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS membership_history (
    id          TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    user_id     TEXT NOT NULL DEFAULT '',
    event_type  TEXT NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    created_by  TEXT NOT NULL DEFAULT 'SYSTEM',
    created_at  BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE membership_history ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "membership_history_select_all" ON membership_history;
CREATE POLICY "membership_history_select_all" ON membership_history
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "membership_history_insert_auth" ON membership_history;
CREATE POLICY "membership_history_insert_auth" ON membership_history
    FOR INSERT WITH CHECK (true);

-- ═══════════════════════════════════════════════════════
-- 11. TABLE: contact_messages
-- ═══════════════════════════════════════════════════════
CREATE TABLE IF NOT EXISTS contact_messages (
    id         TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    name       TEXT NOT NULL DEFAULT '',
    email      TEXT NOT NULL DEFAULT '',
    subject    TEXT NOT NULL DEFAULT '',
    message    TEXT NOT NULL DEFAULT '',
    is_read    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at BIGINT NOT NULL DEFAULT (EXTRACT(EPOCH FROM NOW()) * 1000)::BIGINT
);

ALTER TABLE contact_messages ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "contact_messages_select_all" ON contact_messages;
CREATE POLICY "contact_messages_select_all" ON contact_messages
    FOR SELECT USING (true);

DROP POLICY IF EXISTS "contact_messages_insert_all" ON contact_messages;
CREATE POLICY "contact_messages_insert_all" ON contact_messages
    FOR INSERT WITH CHECK (true);

DROP POLICY IF EXISTS "contact_messages_update_auth" ON contact_messages;
CREATE POLICY "contact_messages_update_auth" ON contact_messages
    FOR UPDATE USING (true);

DROP POLICY IF EXISTS "contact_messages_delete_auth" ON contact_messages;
CREATE POLICY "contact_messages_delete_auth" ON contact_messages
    FOR DELETE USING (true);

-- ═══════════════════════════════════════════════════════
-- 12. STORAGE: Bucket "media" + Policies
-- ═══════════════════════════════════════════════════════
INSERT INTO storage.buckets (id, name, public)
VALUES ('media', 'media', true)
ON CONFLICT (id) DO NOTHING;

DO $$ BEGIN
  CREATE POLICY "media_select" ON storage.objects FOR SELECT USING (bucket_id = 'media');
EXCEPTION WHEN duplicate_object THEN NULL;
END $$;

DO $$ BEGIN
  CREATE POLICY "media_insert" ON storage.objects FOR INSERT WITH CHECK (bucket_id = 'media');
EXCEPTION WHEN duplicate_object THEN NULL;
END $$;

DO $$ BEGIN
  CREATE POLICY "media_update" ON storage.objects FOR UPDATE USING (bucket_id = 'media');
EXCEPTION WHEN duplicate_object THEN NULL;
END $$;

DO $$ BEGIN
  CREATE POLICY "media_delete" ON storage.objects FOR DELETE USING (bucket_id = 'media');
EXCEPTION WHEN duplicate_object THEN NULL;
END $$;

-- ═══════════════════════════════════════════════════════
-- 13. DONNEES INITIALES: Organisation MIVAL/UNILI-RDC
-- ═══════════════════════════════════════════════════════
INSERT INTO organization (id, name, mission, vision, objectives, address, phone, email, website, history, founded_date)
VALUES (
    '1',
    'MIVAL/UNILI-RDC - MIVUKARDS ALUMNI de l''Universite de Likasi',
    'Promouvoir la solidarite, l''entraide et le developpement professionnel entre les anciens etudiants de l''Universite de Likasi.',
    'Etre le reseau de reference des alumni de l''Universite de Likasi, contribuant activement au developpement de la RDC.',
    'Renforcer les liens entre les alumni; Soutenir les initiatives educatives; Promouvoir l''excellence academique; Contribuer au developpement communautaire.',
    'Likasi, Haut-Katanga, RDC',
    '+243812345678',
    'contact@mival-unili.org',
    'https://mival-unili.org',
    'MIVAL/UNILI-RDC est l''association des MIVUKARDS ALUMNI de l''Universite de Likasi, creee pour maintenir et renforcer les liens entre les anciens etudiants.',
    '2020-01-01'
)
ON CONFLICT (id) DO UPDATE SET
    name = EXCLUDED.name,
    mission = EXCLUDED.mission,
    vision = EXCLUDED.vision,
    objectives = EXCLUDED.objectives,
    address = EXCLUDED.address,
    phone = EXCLUDED.phone,
    email = EXCLUDED.email,
    website = EXCLUDED.website,
    history = EXCLUDED.history,
    founded_date = EXCLUDED.founded_date;

-- ═══════════════════════════════════════════════════════════════════════
-- TABLES CREEES :
--   users, activities, events, documents, gallery,
--   membership_requests, organization, team_members,
--   audit_logs, membership_history, contact_messages
--
-- STORAGE :
--   Bucket "media" (public) avec policies SELECT/INSERT/UPDATE/DELETE
--
-- DONNEES INITIALES :
--   Organisation MIVAL/UNILI-RDC inseree
-- ═══════════════════════════════════════════════════════════════════════

