-- ════════════════════════════════════════════════════
-- MIGRATION: Mise à jour des champs du formulaire d'adhésion
-- Date: 2026-03-26
--
-- Changements:
--   - Remplacer "birthdate" par "department"
--   - Remplacer "profession" par "edition"
--   - Supprimer "id_card_url"
--   - Ajouter "user_id" si manquant
-- ════════════════════════════════════════════════════

-- 1. Ajouter les nouvelles colonnes
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS department TEXT NOT NULL DEFAULT '';
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS edition TEXT NOT NULL DEFAULT '';
ALTER TABLE membership_requests ADD COLUMN IF NOT EXISTS user_id TEXT NOT NULL DEFAULT '';

-- 2. (Optionnel) Supprimer les anciennes colonnes
-- ⚠️ Décommenter ces lignes SEULEMENT après avoir vérifié que tout fonctionne
-- ALTER TABLE membership_requests DROP COLUMN IF EXISTS birthdate;
-- ALTER TABLE membership_requests DROP COLUMN IF EXISTS profession;
-- ALTER TABLE membership_requests DROP COLUMN IF EXISTS id_card_url;

-- Note: Tant que les anciennes colonnes existent, elles ne gêneront pas
-- car le modèle Kotlin ne les utilise plus (ignoreUnknownKeys peut être activé).
-- Il est recommandé de les supprimer une fois la migration validée.

