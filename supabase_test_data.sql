-- ═══════════════════════════════════════════════════════════════════════
-- DONNEES DE TEST — MIVAL/UNILI-RDC (MIVUKARDS ALUMNI)
-- Projet : obkefuupgsdjxsvkypms
-- A executer APRES supabase_init_complete.sql
-- ═══════════════════════════════════════════════════════════════════════

-- ═══════════════════════════════════════════════════════
-- 1. ORGANISATION
-- ═══════════════════════════════════════════════════════
INSERT INTO organization (id, name, mission, vision, objectives, address, phone, email, website, history, logo_url, founded_date)
VALUES (
    '1',
    'MIVAL/UNILI-RDC — MIVUKARDS ALUMNI de l''Universite de Likasi',
    'Promouvoir la solidarite, l''entraide et le developpement professionnel entre les anciens etudiants de l''Universite de Likasi. Contribuer au rayonnement academique et social de l''UNILI.',
    'Devenir le reseau de reference des alumni de l''Universite de Likasi en RDC et dans la diaspora, un moteur de developpement durable et d''excellence academique.',
    'Renforcer les liens fraternels entre les anciens etudiants; Soutenir les initiatives educatives et sociales; Promouvoir l''excellence academique a l''UNILI; Contribuer au developpement communautaire de Likasi et du Haut-Katanga; Faciliter l''insertion professionnelle des jeunes diplomes; Organiser des evenements culturels et scientifiques.',
    'Avenue Kikontwe, Commune de Likasi, Haut-Katanga, RDC',
    '+243 81 234 5678',
    'contact@mival-unili.org',
    'https://mival-unili.org',
    'MIVAL/UNILI-RDC (MIVUKARDS ALUMNI de l''Universite de Likasi) est une association fondee par des anciens etudiants de l''Universite de Likasi, dans le Haut-Katanga. Creee dans l''esprit de solidarite et de fraternite qui caracterise les MIVUKARDS, l''association vise a maintenir les liens tisses durant les annees universitaires et a contribuer positivement au developpement de la communaute. Depuis sa creation, MIVAL a organise de nombreuses activites sociales, educatives et culturelles, touchant des centaines de beneficiaires a Likasi, Lubumbashi, Kinshasa et dans la diaspora.',
    '',
    '2020-06-15'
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

-- ═══════════════════════════════════════════════════════
-- 2. UTILISATEURS (Admin + Membres test)
-- ═══════════════════════════════════════════════════════
INSERT INTO users (id, email, display_name, role, membership_status, created_at) VALUES
    ('admin_001', 'admin@mival.com', 'Administrateur MIVAL', 'ADMIN', 'NOT_SUBMITTED', 1700000000000),
    ('member_001', 'jean.kabongo@gmail.com', 'Jean Kabongo Muteba', 'MEMBER', 'ACCEPTED', 1705000000000),
    ('member_002', 'marie.ngoy@gmail.com', 'Marie Ngoy Kalala', 'MEMBER', 'ACCEPTED', 1706000000000),
    ('member_003', 'patrick.ilunga@gmail.com', 'Patrick Ilunga Mwamba', 'MEMBER', 'ACCEPTED', 1707000000000),
    ('member_004', 'grace.mwila@gmail.com', 'Grace Mwila Kasongo', 'MEMBER', 'PENDING', 1708000000000),
    ('member_005', 'david.kyungu@gmail.com', 'David Kyungu Nkulu', 'MEMBER', 'ACCEPTED', 1709000000000),
    ('member_006', 'esther.kapinga@gmail.com', 'Esther Kapinga Lwamba', 'MEMBER', 'ACCEPTED', 1710000000000),
    ('member_007', 'paul.kaseba@gmail.com', 'Paul Kaseba Mulongo', 'MEMBER', 'NOT_SUBMITTED', 1711000000000),
    ('member_008', 'sarah.mbuyu@gmail.com', 'Sarah Mbuyu Tshilumba', 'MEMBER', 'ACCEPTED', 1712000000000),
    ('member_009', 'pierre.banza@gmail.com', 'Pierre Banza Kazembe', 'MEMBER', 'REJECTED', 1713000000000),
    ('member_010', 'rachel.nsenga@gmail.com', 'Rachel Nsenga Mujinga', 'MEMBER', 'ACCEPTED', 1714000000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 3. MEMBRES DU COMITE DIRECTEUR
-- ═══════════════════════════════════════════════════════
INSERT INTO team_members (id, firstname, lastname, position, email, phone, photo_url, bio, department, created_at) VALUES
    ('tm_001', 'Jean', 'Kabongo Muteba', 'President', 'jean.kabongo@gmail.com', '+243 97 123 4567', '',
     'Ancien etudiant de la Faculte de Droit de l''UNILI, promotion 2010. Avocat au Barreau de Lubumbashi et membre fondateur de MIVAL. Passione par le developpement communautaire et la justice sociale.',
     'Direction', 1700000000000),
    ('tm_002', 'Marie', 'Ngoy Kalala', 'Vice-Presidente', 'marie.ngoy@gmail.com', '+243 81 456 7890', '',
     'Diplome en Sciences Economiques de l''UNILI, promotion 2012. Experte en microfinance et inclusion financiere. Elle coordonne les projets de developpement economique de l''association.',
     'Direction', 1700100000000),
    ('tm_003', 'Patrick', 'Ilunga Mwamba', 'Secretaire General', 'patrick.ilunga@gmail.com', '+243 99 321 6543', '',
     'Ingenieur civil diplome de l''UNILI en 2011. Travaille dans le secteur minier a Likasi. Il assure la coordination administrative de l''association.',
     'Administration', 1700200000000),
    ('tm_004', 'Grace', 'Mwila Kasongo', 'Tresoriere', 'grace.mwila@gmail.com', '+243 85 654 3210', '',
     'Comptable agree, diplome de la Faculte de Sciences Economiques de l''UNILI, promotion 2013. Elle gere les finances de l''association avec rigueur et transparence.',
     'Finances', 1700300000000),
    ('tm_005', 'David', 'Kyungu Nkulu', 'Responsable Communication', 'david.kyungu@gmail.com', '+243 82 789 0123', '',
     'Journaliste et communicateur, diplome de l''UNILI en Lettres et Civilisations. Il gere la communication et les relations publiques de MIVAL.',
     'Communication', 1700400000000),
    ('tm_006', 'Esther', 'Kapinga Lwamba', 'Responsable Social', 'esther.kapinga@gmail.com', '+243 84 567 8901', '',
     'Assistante sociale diplome de l''UNILI. Elle coordonne les actions sociales et humanitaires de l''association, notamment les dons aux orphelinats et aux familles vulnerables.',
     'Social', 1700500000000),
    ('tm_007', 'Paul', 'Kaseba Mulongo', 'Conseiller Juridique', 'paul.kaseba@gmail.com', '+243 81 890 1234', '',
     'Magistrat et ancien professeur de Droit a l''UNILI. Il apporte son expertise juridique au fonctionnement de l''association.',
     'Juridique', 1700600000000),
    ('tm_008', 'Sarah', 'Mbuyu Tshilumba', 'Responsable Academique', 'sarah.mbuyu@gmail.com', '+243 97 234 5678', '',
     'Docteure en Medecine diplome de l''UNILI. Elle coordonne les activites liees a l''excellence academique et au mentorat des etudiants actuels.',
     'Academique', 1700700000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 4. ACTIVITES
-- ═══════════════════════════════════════════════════════
INSERT INTO activities (id, title, description, date, location, category, photo_urls, created_at) VALUES
    ('act_001',
     'Don de fournitures scolaires a l''Orphelinat Tumaini',
     'MIVAL a organise une collecte de fournitures scolaires pour les enfants de l''Orphelinat Tumaini de Likasi. Plus de 200 kits scolaires complets (cahiers, stylos, crayons, regles, sacs) ont ete distribues aux orphelins en age scolaire. Cette action s''inscrit dans notre engagement pour l''education des enfants vulnerables.',
     '15 Mar 2026', 'Orphelinat Tumaini, Likasi', 'Social',
     '[]'::JSONB, 1742000000000),

    ('act_002',
     'Formation en entrepreneuriat pour jeunes diplomes',
     'Un atelier de 3 jours sur l''entrepreneuriat et la creation d''entreprise a ete organise en partenariat avec la Chambre de Commerce du Haut-Katanga. 45 jeunes diplomes de l''UNILI ont beneficie de formations pratiques sur le business plan, la gestion financiere et le marketing digital.',
     '20 Fev 2026', 'Salle Polyvalente UNILI, Likasi', 'Education',
     '[]'::JSONB, 1740000000000),

    ('act_003',
     'Campagne de sensibilisation sante communautaire',
     'En collaboration avec le Centre Hospitalier de Likasi, MIVAL a organise une journee de depistage gratuit du diabete et de l''hypertension. Plus de 300 personnes ont ete depistees et sensibilisees sur les maladies chroniques. Des medicaments ont ete offerts aux personnes diagnostiquees.',
     '10 Jan 2026', 'Place de la Poste, Likasi', 'Sante',
     '[]'::JSONB, 1736500000000),

    ('act_004',
     'Reboisement du campus universitaire',
     'MIVAL a plante 500 arbres sur le campus de l''Universite de Likasi dans le cadre de son programme environnemental. Cette initiative vise a lutter contre la deforestation et a embellir l''espace universitaire pour les generations futures.',
     '22 Dec 2025', 'Campus UNILI, Likasi', 'Environnement',
     '[]'::JSONB, 1734800000000),

    ('act_005',
     'Distribution de vivres aux familles vulnerables',
     'A l''occasion des fetes de fin d''annee, MIVAL a distribue 150 colis alimentaires aux familles les plus demunies de Likasi. Chaque colis contenait du riz, de la farine de mais, de l''huile, du sel et du sucre pour une valeur de 50 USD.',
     '24 Dec 2025', 'Commune de Likasi', 'Social',
     '[]'::JSONB, 1734900000000),

    ('act_006',
     'Atelier de mentorat academique',
     'Des anciens de l''UNILI ont partage leur experience avec 80 etudiants actuels lors d''un atelier de mentorat. Les thematiques couvertes incluaient la reussite academique, la preparation aux examens, les opportunites de bourses et l''insertion professionnelle.',
     '05 Nov 2025', 'Amphitheatre A, UNILI', 'Education',
     '[]'::JSONB, 1730700000000),

    ('act_007',
     'Tournoi de football inter-promotions',
     'MIVAL a organise un tournoi de football reunissant 8 equipes d''anciennes promotions de l''UNILI. L''evenement, qui a attire plus de 500 spectateurs, visait a renforcer les liens entre les differentes generations d''alumni.',
     '18 Oct 2025', 'Stade Municipal de Likasi', 'Sport',
     '[]'::JSONB, 1729100000000),

    ('act_008',
     'Conference sur l''intelligence artificielle',
     'Le Dr. Pierre Banza, membre de MIVAL et chercheur en IA, a anime une conference sur les applications de l''intelligence artificielle en Afrique. Plus de 120 participants, etudiants et professionnels, ont assiste a cet evenement innovant.',
     '30 Sep 2025', 'Salle des Conferences UNILI', 'Education',
     '[]'::JSONB, 1727600000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 5. EVENEMENTS A VENIR
-- ═══════════════════════════════════════════════════════
INSERT INTO events (id, title, description, date, location, photo_urls, video_urls, created_at) VALUES
    ('evt_001',
     'Assemblee Generale Annuelle 2026',
     'L''Assemblee Generale Annuelle de MIVAL/UNILI-RDC se tiendra le 25 avril 2026. A l''ordre du jour : bilan des activites 2025-2026, rapport financier, election du nouveau bureau, et planification strategique 2026-2027. Tous les membres en regle sont invites a participer. Une participation en ligne sera egalement possible via Zoom.',
     '25 Avr 2026', 'Grand Amphitheatre UNILI, Likasi',
     '[]'::JSONB, '[]'::JSONB, 1743500000000),

    ('evt_002',
     'Gala de charite MIVAL 2026',
     'Le traditionnel Gala de charite de MIVAL se tiendra le 15 mai 2026. Cette soiree de prestige reunira les alumni, partenaires et sympathisants autour d''un diner de gala. Les fonds recoltes seront destines au financement de bourses d''etudes pour les etudiants meritants de l''UNILI.',
     '15 Mai 2026', 'Hotel Karavia, Lubumbashi',
     '[]'::JSONB, '[]'::JSONB, 1744000000000),

    ('evt_003',
     'Journee Portes Ouvertes UNILI',
     'MIVAL co-organise avec l''UNILI une journee portes ouvertes pour les futurs etudiants. Les alumni partageront leurs experiences et guideront les jeunes bacheliers dans leur choix de filiere. Des stands d''information seront installes pour chaque faculte.',
     '10 Jun 2026', 'Campus UNILI, Likasi',
     '[]'::JSONB, '[]'::JSONB, 1745000000000),

    ('evt_004',
     'Seminaire sur le leadership feminin',
     'MIVAL organise un seminaire de 2 jours sur le leadership feminin en partenariat avec ONU Femmes. L''evenement vise a encourager et former les femmes alumni dans des postes de responsabilite. Intervenantes : Marie Ngoy (Vice-Presidente MIVAL), Dr. Sarah Mbuyu, et d''autres personnalites.',
     '20 Jun 2026', 'Centre Culturel de Likasi',
     '[]'::JSONB, '[]'::JSONB, 1745500000000),

    ('evt_005',
     'Hackathon Tech4Likasi',
     'Premier hackathon technologique organise par MIVAL ! Pendant 48 heures, des equipes de developpeurs, designers et entrepreneurs travailleront sur des solutions numeriques pour les defis de la ville de Likasi. Thematiques : sante, education, agriculture, et mobilite urbaine.',
     '05 Jul 2026', 'Salle Polyvalente UNILI, Likasi',
     '[]'::JSONB, '[]'::JSONB, 1746500000000),

    ('evt_006',
     'Ceremonie de remise de bourses',
     'MIVAL remettra 20 bourses d''etudes completes a des etudiants meritants de l''Universite de Likasi. Les laureats seront selectionnes sur criteres academiques et sociaux. La ceremonie sera suivie d''un cocktail en l''honneur des boursiers et de leurs familles.',
     '15 Aou 2026', 'Grand Amphitheatre UNILI, Likasi',
     '[]'::JSONB, '[]'::JSONB, 1750000000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 6. DOCUMENTS
-- ═══════════════════════════════════════════════════════
INSERT INTO documents (id, title, type, category, description, file_url, file_size, created_at) VALUES
    ('doc_001', 'Statuts de MIVAL/UNILI-RDC', 'PDF', 'STATUTES',
     'Document officiel des statuts de l''association MIVAL/UNILI-RDC, approuves lors de l''Assemblee Generale Constitutive. Definit les objectifs, la structure, les organes dirigeants et les modalites d''adhesion.',
     '', '2.4 MB', 1700000000000),

    ('doc_002', 'Reglement d''Ordre Interieur (ROI)', 'PDF', 'ROI',
     'Reglement d''ordre interieur de MIVAL/UNILI-RDC. Precise les regles de fonctionnement interne, les droits et devoirs des membres, les procedures disciplinaires et les modalites de reunion.',
     '', '1.8 MB', 1700100000000),

    ('doc_003', 'Rapport Annuel 2025', 'PDF', 'OTHER',
     'Rapport annuel des activites de MIVAL pour l''annee 2025. Comprend le bilan des activites, le rapport financier, les statistiques de membership et les perspectives pour 2026.',
     '', '5.2 MB', 1735000000000),

    ('doc_004', 'Proces-Verbal AG 2025', 'PDF', 'OTHER',
     'Proces-verbal de l''Assemblee Generale Annuelle de MIVAL tenue le 20 avril 2025 a Likasi. Contient les deliberations, resolutions adoptees et les resultats des elections.',
     '', '3.1 MB', 1713000000000),

    ('doc_005', 'Charte des Valeurs MIVAL', 'PDF', 'OTHER',
     'Document de reference definissant les valeurs fondamentales de MIVAL : Solidarite, Entraide, Transparence, Engagement, Excellence et Fraternite. Sert de guide ethique pour tous les membres.',
     '', '1.2 MB', 1700200000000),

    ('doc_006', 'Guide d''adhesion', 'PDF', 'OTHER',
     'Guide pratique pour les nouveaux membres souhaitant adherer a MIVAL/UNILI-RDC. Explique les conditions d''adhesion, la procedure d''inscription, les cotisations et les avantages membres.',
     '', '0.8 MB', 1700300000000),

    ('doc_007', 'Plan Strategique 2025-2030', 'PDF', 'OTHER',
     'Plan strategique quinquennal de MIVAL definissant les axes prioritaires : education, sante, entrepreneuriat, culture et environnement. Inclut les objectifs chiffres et les indicateurs de performance.',
     '', '4.5 MB', 1720000000000),

    ('doc_008', 'Bulletin trimestriel - Q1 2026', 'PDF', 'OTHER',
     'Bulletin d''information trimestriel de MIVAL pour le premier trimestre 2026. Actualites, portraits de membres, evenements a venir et realisations recentes.',
     '', '3.8 MB', 1741000000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 7. GALERIE (Photos et Videos)
-- ═══════════════════════════════════════════════════════
INSERT INTO gallery (id, title, description, image_url, video_url, type, category, album_id, created_at) VALUES
    ('gal_001', 'Distribution de kits scolaires',
     'Les enfants de l''Orphelinat Tumaini recevant leurs kits scolaires offerts par MIVAL.',
     '', '', 'image', 'Social', 'album_social', 1742000000000),

    ('gal_002', 'Atelier entrepreneuriat - Jour 1',
     'Les participants a l''atelier de formation en entrepreneuriat organise par MIVAL.',
     '', '', 'image', 'Education', 'album_education', 1740000000000),

    ('gal_003', 'Depistage gratuit - Place de la Poste',
     'La file d''attente pour le depistage gratuit du diabete organise par MIVAL a Likasi.',
     '', '', 'image', 'Sante', 'album_sante', 1736500000000),

    ('gal_004', 'Plantation d''arbres sur le campus',
     'Les membres de MIVAL plantant des arbres sur le campus de l''UNILI.',
     '', '', 'image', 'Environnement', 'album_environnement', 1734800000000),

    ('gal_005', 'Finale du tournoi de football',
     'La remise du trophee a l''equipe gagnante du tournoi inter-promotions.',
     '', '', 'image', 'Sport', 'album_sport', 1729100000000),

    ('gal_006', 'Conference sur l''IA',
     'Le Dr. Pierre Banza presentant les applications de l''IA en Afrique.',
     '', '', 'image', 'Education', 'album_education', 1727600000000),

    ('gal_007', 'Reunion du bureau executif',
     'Les membres du comite directeur de MIVAL lors de leur reunion mensuelle.',
     '', '', 'image', 'Administration', 'album_admin', 1726000000000),

    ('gal_008', 'Video - Ceremonie de lancement MIVAL',
     'Video de la ceremonie officielle de lancement de MIVAL/UNILI-RDC.',
     '', '', 'video', 'Evenement', 'album_evenement', 1700000000000),

    ('gal_009', 'Distribution de vivres - Noel 2025',
     'Les familles beneficiaires lors de la distribution de colis alimentaires.',
     '', '', 'image', 'Social', 'album_social', 1734900000000),

    ('gal_010', 'Mentorat academique - UNILI',
     'Echanges entre alumni et etudiants lors de l''atelier de mentorat.',
     '', '', 'image', 'Education', 'album_education', 1730700000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 8. DEMANDES D'ADHESION
-- ═══════════════════════════════════════════════════════
INSERT INTO membership_requests (id, user_id, lastname, postname, firstname, gender, department, edition, address, phone, email, photo_url, accepted_statutes, accepted_roi, accepted_values, status, admin_comment, reviewed_at, reviewed_by, created_at) VALUES
    ('mr_001', 'member_001', 'Kabongo Muteba', '', 'Jean', 'Masculin',
     'Faculte de Droit', 'Promotion 2010',
     'Avenue Moero 45, Lubumbashi', '+243 97 123 4567', 'jean.kabongo@gmail.com',
     '', TRUE, TRUE, TRUE, 'ACCEPTED', 'Dossier complet et conforme. Bienvenue !',
     1705500000000, 'admin_001', 1705000000000),

    ('mr_002', 'member_002', 'Ngoy Kalala', '', 'Marie', 'Feminin',
     'Faculte des Sciences Economiques', 'Promotion 2012',
     'Boulevard Kamanyola 12, Likasi', '+243 81 456 7890', 'marie.ngoy@gmail.com',
     '', TRUE, TRUE, TRUE, 'ACCEPTED', 'Excellent profil. Adhesion approuvee.',
     1706500000000, 'admin_001', 1706000000000),

    ('mr_003', 'member_003', 'Ilunga Mwamba', '', 'Patrick', 'Masculin',
     'Faculte Polytechnique', 'Promotion 2011',
     'Quartier Industriel, Likasi', '+243 99 321 6543', 'patrick.ilunga@gmail.com',
     '', TRUE, TRUE, TRUE, 'ACCEPTED', 'Ingenieur confirme. Bienvenue dans MIVAL.',
     1707500000000, 'admin_001', 1707000000000),

    ('mr_004', 'member_004', 'Mwila Kasongo', 'Bupe', 'Grace', 'Feminin',
     'Faculte des Sciences Economiques', 'Promotion 2013',
     'Commune de Lubumbashi', '+243 85 654 3210', 'grace.mwila@gmail.com',
     '', TRUE, TRUE, TRUE, 'PENDING', '',
     0, '', 1708000000000),

    ('mr_005', 'member_009', 'Banza Kazembe', '', 'Pierre', 'Masculin',
     'Faculte des Lettres', 'Promotion 2015',
     'Quartier Latin, Kinshasa', '+243 83 111 2222', 'pierre.banza@gmail.com',
     '', TRUE, FALSE, TRUE, 'REJECTED', 'Le candidat n''a pas accepte le ROI. Merci de resoumettre apres acceptation.',
     1713500000000, 'admin_001', 1713000000000),

    ('mr_006', 'member_005', 'Kyungu Nkulu', '', 'David', 'Masculin',
     'Faculte des Lettres et Civilisations', 'Promotion 2014',
     'Avenue de la Paix, Likasi', '+243 82 789 0123', 'david.kyungu@gmail.com',
     '', TRUE, TRUE, TRUE, 'ACCEPTED', 'Communicateur talentueux. Bienvenue !',
     1709500000000, 'admin_001', 1709000000000),

    ('mr_007', 'member_006', 'Kapinga Lwamba', '', 'Esther', 'Feminin',
     'Faculte des Sciences Sociales', 'Promotion 2012',
     'Commune de Likasi', '+243 84 567 8901', 'esther.kapinga@gmail.com',
     '', TRUE, TRUE, TRUE, 'ACCEPTED', 'Profil social remarquable. Adhesion confirmee.',
     1710500000000, 'admin_001', 1710000000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 9. HISTORIQUE DES ADHESIONS
-- ═══════════════════════════════════════════════════════
INSERT INTO membership_history (id, user_id, event_type, description, created_by, created_at) VALUES
    ('mh_001', 'member_001', 'SUBMISSION', 'Demande d''adhesion soumise par Jean Kabongo Muteba', 'member_001', 1705000000000),
    ('mh_002', 'member_001', 'APPROVAL', 'Adhesion approuvee par l''administrateur', 'admin_001', 1705500000000),
    ('mh_003', 'member_002', 'SUBMISSION', 'Demande d''adhesion soumise par Marie Ngoy Kalala', 'member_002', 1706000000000),
    ('mh_004', 'member_002', 'APPROVAL', 'Adhesion approuvee par l''administrateur', 'admin_001', 1706500000000),
    ('mh_005', 'member_003', 'SUBMISSION', 'Demande d''adhesion soumise par Patrick Ilunga Mwamba', 'member_003', 1707000000000),
    ('mh_006', 'member_003', 'APPROVAL', 'Adhesion approuvee par l''administrateur', 'admin_001', 1707500000000),
    ('mh_007', 'member_004', 'SUBMISSION', 'Demande d''adhesion soumise par Grace Mwila Kasongo — En attente de validation', 'member_004', 1708000000000),
    ('mh_008', 'member_009', 'SUBMISSION', 'Demande d''adhesion soumise par Pierre Banza Kazembe', 'member_009', 1713000000000),
    ('mh_009', 'member_009', 'REJECTION', 'Adhesion rejetee : ROI non accepte', 'admin_001', 1713500000000),
    ('mh_010', 'member_005', 'SUBMISSION', 'Demande d''adhesion soumise par David Kyungu Nkulu', 'member_005', 1709000000000),
    ('mh_011', 'member_005', 'APPROVAL', 'Adhesion approuvee par l''administrateur', 'admin_001', 1709500000000),
    ('mh_012', 'member_006', 'SUBMISSION', 'Demande d''adhesion soumise par Esther Kapinga Lwamba', 'member_006', 1710000000000),
    ('mh_013', 'member_006', 'APPROVAL', 'Adhesion approuvee par l''administrateur', 'admin_001', 1710500000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 10. JOURNAL D'AUDIT
-- ═══════════════════════════════════════════════════════
INSERT INTO audit_logs (id, user_id, user_name, action, details, "timestamp") VALUES
    ('al_001', 'admin_001', 'Administrateur MIVAL', 'LOGIN', 'Connexion administrateur depuis l''application mobile', 1742000000000),
    ('al_002', 'admin_001', 'Administrateur MIVAL', 'ACTIVITY_ADDED', 'Activite ajoutee : Don de fournitures scolaires a l''Orphelinat Tumaini', 1742000100000),
    ('al_003', 'admin_001', 'Administrateur MIVAL', 'ACTIVITY_ADDED', 'Activite ajoutee : Formation en entrepreneuriat pour jeunes diplomes', 1740000100000),
    ('al_004', 'admin_001', 'Administrateur MIVAL', 'EVENT_ADDED', 'Evenement ajoute : Assemblee Generale Annuelle 2026', 1743500100000),
    ('al_005', 'admin_001', 'Administrateur MIVAL', 'MEMBER_ADDED', 'Membre du comite ajoute : Jean Kabongo Muteba - President', 1700000100000),
    ('al_006', 'admin_001', 'Administrateur MIVAL', 'MEMBER_ADDED', 'Membre du comite ajoute : Marie Ngoy Kalala - Vice-Presidente', 1700100100000),
    ('al_007', 'admin_001', 'Administrateur MIVAL', 'MEMBERSHIP_APPROVED', 'Adhesion approuvee pour Jean Kabongo Muteba', 1705500000000),
    ('al_008', 'admin_001', 'Administrateur MIVAL', 'MEMBERSHIP_APPROVED', 'Adhesion approuvee pour Marie Ngoy Kalala', 1706500000000),
    ('al_009', 'admin_001', 'Administrateur MIVAL', 'MEMBERSHIP_REJECTED', 'Adhesion rejetee pour Pierre Banza Kazembe — Motif : ROI non accepte', 1713500000000),
    ('al_010', 'admin_001', 'Administrateur MIVAL', 'DOCUMENT_ADDED', 'Document ajoute : Statuts de MIVAL/UNILI-RDC', 1700000200000),
    ('al_011', 'admin_001', 'Administrateur MIVAL', 'DOCUMENT_ADDED', 'Document ajoute : Reglement d''Ordre Interieur (ROI)', 1700100200000),
    ('al_012', 'admin_001', 'Administrateur MIVAL', 'GALLERY_ADDED', 'Media ajoute a la galerie : Distribution de kits scolaires', 1742000200000),
    ('al_013', 'admin_001', 'Administrateur MIVAL', 'INFO_MODIFIED', 'Informations de l''organisation mises a jour', 1735000000000),
    ('al_014', 'member_001', 'Jean Kabongo Muteba', 'LOGIN', 'Connexion membre', 1741000000000),
    ('al_015', 'member_002', 'Marie Ngoy Kalala', 'LOGIN', 'Connexion membre', 1741500000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════
-- 11. MESSAGES DE CONTACT
-- ═══════════════════════════════════════════════════════
INSERT INTO contact_messages (id, name, email, subject, message, is_read, created_at) VALUES
    ('cm_001', 'Thierry Mwenze', 'thierry.mwenze@yahoo.fr', 'Demande d''information sur l''adhesion',
     'Bonjour, je suis un ancien etudiant de l''UNILI (Faculte de Medecine, promotion 2018). Je souhaiterais obtenir des informations sur la procedure d''adhesion a MIVAL. Quelles sont les conditions et les cotisations ? Merci d''avance.',
     TRUE, 1740000000000),

    ('cm_002', 'Claudine Mwamba', 'claudine.m@gmail.com', 'Proposition de partenariat',
     'Bonjour, je represente l''ONG Espoir pour Demain basee a Likasi. Nous souhaitons explorer des possibilites de partenariat avec MIVAL pour des projets communs dans le domaine de l''education. Pourrions-nous organiser une reunion ?',
     TRUE, 1741000000000),

    ('cm_003', 'Eric Mukendi', 'eric.mukendi@outlook.com', 'Benevolat pour le Gala de charite',
     'Bonjour, je suis etudiant en derniere annee a l''UNILI et j''aimerais me porter volontaire pour aider a l''organisation du Gala de charite MIVAL 2026. Comment puis-je m''inscrire comme benevole ?',
     FALSE, 1743000000000),

    ('cm_004', 'Prof. Albert Kanyinda', 'a.kanyinda@unili.ac.cd', 'Invitation conference academique',
     'Chers responsables de MIVAL, au nom du Decanat de la Faculte des Sciences, j''ai l''honneur de vous inviter a participer a la Conference Scientifique Internationale qui se tiendra a l''UNILI du 10 au 12 septembre 2026. Nous comptons sur la participation active de vos membres.',
     FALSE, 1744000000000),

    ('cm_005', 'Josephine Katanga', 'j.katanga@gmail.com', 'Temoignage de gratitude',
     'Je tiens a remercier MIVAL pour les fournitures scolaires offertes a l''Orphelinat Tumaini ou travaille ma soeur. Les enfants etaient tellement heureux ! Que Dieu vous benisse pour ce geste noble. Continuez ainsi !',
     TRUE, 1742500000000)
ON CONFLICT (id) DO NOTHING;

-- ═══════════════════════════════════════════════════════════════════════
-- DONNEES DE TEST INSEREES :
--   • 1  organisation (MIVAL/UNILI-RDC)
--   • 11 utilisateurs (1 admin + 10 membres)
--   • 8  membres du comite directeur
--   • 8  activites realisees
--   • 6  evenements a venir
--   • 8  documents officiels
--   • 10 elements de galerie
--   • 7  demandes d'adhesion (4 acceptees, 1 en attente, 1 rejetee, 1 acceptee)
--   • 13 entrees d'historique d'adhesion
--   • 15 entrees de journal d'audit
--   • 5  messages de contact
--
-- Compte admin : admin@mival.com / admin123
-- ═══════════════════════════════════════════════════════════════════════

