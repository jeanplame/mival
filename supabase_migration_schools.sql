-- ════════════════════════════════════════════════════
-- TABLE: schools (Facultés/Écoles)
-- ════════════════════════════════════════════════════
-- Cette table stocke la liste des facultés et écoles disponibles

CREATE TABLE IF NOT EXISTS schools (
    id        TEXT PRIMARY KEY DEFAULT gen_random_uuid()::TEXT,
    name      TEXT NOT NULL,
    description TEXT NOT NULL DEFAULT '',
    created_by TEXT NOT NULL DEFAULT '',
    created_at BIGINT NOT NULL DEFAULT extract(epoch from now())::bigint * 1000,
    updated_at BIGINT NOT NULL DEFAULT extract(epoch from now())::bigint * 1000
);

-- ════════════════════════════════════════════════════
-- Index pour les performances
-- ════════════════════════════════════════════════════
CREATE INDEX IF NOT EXISTS idx_schools_name ON schools(name);

-- ════════════════════════════════════════════════════
-- Permissions Row Level Security (RLS)
-- ════════════════════════════════════════════════════
ALTER TABLE schools ENABLE ROW LEVEL SECURITY;

-- Lecture publique : tous les utilisateurs peuvent voir les écoles
CREATE POLICY "schools_select_public" ON schools
    FOR SELECT USING (true);

-- Création/modification/suppression : admin seulement
-- (À adapter selon la structure de contrôle d'accès)

-- ════════════════════════════════════════════════════
-- Données initiales (exemples)
-- ════════════════════════════════════════════════════
INSERT INTO schools (name, description, created_by) VALUES
    ('Faculté de Médecine', 'Médecine générale et spécialisée', 'admin'),
    ('Faculté de Droit', 'Droit civil, pénal et international', 'admin'),
    ('Faculté des Sciences', 'Sciences exactes et naturelles', 'admin'),
    ('Faculté de Lettres et Sciences Sociales', 'Littérature, histoire et sciences sociales', 'admin'),
    ('École d''Ingénieurs', 'Formation en ingénierie et technologie', 'admin'),
    ('Faculté de Pharmacie', 'Pharmacie et sciences pharmaceutiques', 'admin')
ON CONFLICT DO NOTHING;

