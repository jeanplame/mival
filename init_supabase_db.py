"""
Script d'initialisation de la base de donnees Supabase pour MIVAL/UNILI-RDC
Projet: obkefuupgsdjxsvkypms.supabase.co

Ce script se connecte directement a PostgreSQL et execute le SQL de setup.
"""

import psycopg2
import getpass
import sys
import os

# Configuration du projet Supabase
PROJECT_REF = "obkefuupgsdjxsvkypms"
DB_HOST = f"aws-0-eu-central-1.pooler.supabase.com"
DB_PORT = 6543
DB_NAME = "postgres"
DB_USER = f"postgres.{PROJECT_REF}"

# Chemin vers le script SQL
SQL_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "supabase_init_complete.sql")


def try_connect(host, port, dbname, user, password):
    """Essaye une connexion avec les parametres donnes."""
    try:
        conn = psycopg2.connect(
            host=host,
            port=port,
            dbname=dbname,
            user=user,
            password=password,
            connect_timeout=15,
            sslmode="require"
        )
        return conn
    except Exception as e:
        return str(e)


def main():
    print("=" * 60)
    print("  MIVAL/UNILI-RDC - Initialisation Base de Donnees Supabase")
    print("=" * 60)
    print(f"\nProjet : {PROJECT_REF}")
    print(f"URL    : https://{PROJECT_REF}.supabase.co")
    print()

    # Recuperer le mot de passe (argument ou input)
    if len(sys.argv) > 1:
        db_password = sys.argv[1]
        print("[INFO] Mot de passe fourni en argument.")
    else:
        print("Entrez le mot de passe de votre base de donnees Supabase.")
        print("(Dashboard > Settings > Database > Database password)")
        print()
        db_password = input("Mot de passe DB : ")

    if not db_password:
        print("\n[ERREUR] Mot de passe vide. Abandon.")
        sys.exit(1)

    # Essayer plusieurs configurations de connexion
    connection_configs = [
        # Transaction pooler (port 6543)
        {
            "host": f"aws-0-eu-central-1.pooler.supabase.com",
            "port": 6543,
            "user": f"postgres.{PROJECT_REF}",
            "label": "EU Central 1 (Transaction Pooler)"
        },
        # Session pooler (port 5432)
        {
            "host": f"aws-0-eu-central-1.pooler.supabase.com",
            "port": 5432,
            "user": f"postgres.{PROJECT_REF}",
            "label": "EU Central 1 (Session Pooler)"
        },
        # Direct connection
        {
            "host": f"db.{PROJECT_REF}.supabase.co",
            "port": 5432,
            "user": "postgres",
            "label": "Direct Connection"
        },
        # US East 1
        {
            "host": f"aws-0-us-east-1.pooler.supabase.com",
            "port": 6543,
            "user": f"postgres.{PROJECT_REF}",
            "label": "US East 1 (Transaction Pooler)"
        },
        # US West 1
        {
            "host": f"aws-0-us-west-1.pooler.supabase.com",
            "port": 6543,
            "user": f"postgres.{PROJECT_REF}",
            "label": "US West 1 (Transaction Pooler)"
        },
        # AP Southeast 1
        {
            "host": f"aws-0-ap-southeast-1.pooler.supabase.com",
            "port": 6543,
            "user": f"postgres.{PROJECT_REF}",
            "label": "AP Southeast 1 (Transaction Pooler)"
        },
    ]

    conn = None
    print("\n[INFO] Tentative de connexion a Supabase PostgreSQL...")

    for config in connection_configs:
        print(f"  Essai: {config['label']}...", end=" ", flush=True)
        result = try_connect(
            host=config["host"],
            port=config["port"],
            dbname=DB_NAME,
            user=config["user"],
            password=db_password
        )
        if isinstance(result, str):
            print(f"ECHEC ({result[:60]}...)" if len(result) > 60 else f"ECHEC ({result})")
        else:
            conn = result
            print("OK!")
            print(f"  [CONNECTE] via {config['label']}")
            break

    if conn is None:
        print("\n[ERREUR] Impossible de se connecter a la base de donnees.")
        print("Verifiez :")
        print("  1. Le mot de passe est correct")
        print("  2. Le projet Supabase est actif")
        print("  3. Votre IP n'est pas bloquee par les restrictions reseau")
        print("\nAlternative : copiez le contenu de 'supabase_init_complete.sql'")
        print("dans le SQL Editor du Dashboard Supabase.")
        sys.exit(1)

    conn.autocommit = True
    cursor = conn.cursor()

    # Lire le fichier SQL
    print(f"\n[INFO] Lecture du script SQL: {SQL_FILE}")
    if not os.path.exists(SQL_FILE):
        print(f"[ERREUR] Fichier non trouve: {SQL_FILE}")
        conn.close()
        sys.exit(1)

    with open(SQL_FILE, "r", encoding="utf-8") as f:
        sql_content = f.read()

    # Executer le SQL
    print("[INFO] Execution du script SQL...")
    print("-" * 50)

    # Split par statement pour un meilleur suivi
    # On va executer tout d'un coup car le script est idempotent
    try:
        cursor.execute(sql_content)
        print("[OK] Script SQL execute avec succes!")
    except Exception as e:
        print(f"\n[AVERTISSEMENT] Erreur lors de l'execution en bloc: {e}")
        print("[INFO] Tentative d'execution statement par statement...")

        # Executer chaque statement individuellement
        statements = sql_content.split(";")
        success_count = 0
        error_count = 0

        for i, stmt in enumerate(statements):
            stmt = stmt.strip()
            if not stmt or stmt.startswith("--"):
                continue
            try:
                cursor.execute(stmt + ";")
                success_count += 1
            except Exception as stmt_err:
                error_msg = str(stmt_err).strip()
                # Ignorer les erreurs "already exists"
                if "already exists" in error_msg or "duplicate" in error_msg.lower():
                    success_count += 1
                else:
                    error_count += 1
                    short_stmt = stmt[:80].replace("\n", " ")
                    print(f"  [WARN] {short_stmt}... -> {error_msg[:100]}")

        print(f"\n[RESULTAT] {success_count} statements OK, {error_count} erreurs")

    # Verifier les tables creees
    print("\n[INFO] Verification des tables creees...")
    print("-" * 50)

    expected_tables = [
        "users", "activities", "events", "documents", "gallery",
        "membership_requests", "organization", "team_members",
        "audit_logs", "membership_history", "contact_messages"
    ]

    cursor.execute("""
        SELECT table_name
        FROM information_schema.tables
        WHERE table_schema = 'public'
        ORDER BY table_name;
    """)
    existing_tables = [row[0] for row in cursor.fetchall()]

    all_ok = True
    for table in expected_tables:
        if table in existing_tables:
            # Compter les lignes
            cursor.execute(f'SELECT COUNT(*) FROM "{table}";')
            count = cursor.fetchone()[0]
            print(f"  [OK] {table:30s} ({count} lignes)")
        else:
            print(f"  [MANQUANT] {table}")
            all_ok = False

    # Verifier le bucket storage
    print("\n[INFO] Verification du bucket storage...")
    try:
        cursor.execute("SELECT id, name, public FROM storage.buckets WHERE id = 'media';")
        bucket = cursor.fetchone()
        if bucket:
            print(f"  [OK] Bucket 'media' existe (public={bucket[2]})")
        else:
            print("  [MANQUANT] Bucket 'media'")
            all_ok = False
    except Exception as e:
        print(f"  [WARN] Impossible de verifier le bucket: {e}")

    # Recuperer les cles API
    print("\n[INFO] Recuperation des informations API...")
    print("-" * 50)
    print(f"  URL du projet  : https://{PROJECT_REF}.supabase.co")
    print(f"  Dashboard      : https://supabase.com/dashboard/project/{PROJECT_REF}")
    print(f"  API Settings   : https://supabase.com/dashboard/project/{PROJECT_REF}/settings/api")
    print(f"\n  Pour trouver votre cle anon :")
    print(f"    1. Ouvrez le lien 'API Settings' ci-dessus")
    print(f"    2. Copiez la valeur sous 'anon public'")
    print(f"    3. Collez-la dans SupabaseClient.kt")

    cursor.close()
    conn.close()

    if all_ok:
        print("\n" + "=" * 60)
        print("  INITIALISATION TERMINEE AVEC SUCCES!")
        print("=" * 60)
        print("\nProchaines etapes :")
        print("  1. Copiez la cle 'anon' depuis le Dashboard Supabase")
        print("  2. Collez-la dans SupabaseClient.kt (SUPABASE_ANON_KEY)")
        print("  3. Dashboard > Authentication > Providers > Email > ACTIVER")
        print("  4. Dashboard > Authentication > Settings > Confirm email > DESACTIVER")
        print("  5. Lancez l'application dans Android Studio")
        print("  6. Le Seeder creera les donnees de demo automatiquement")
        print(f"\n  Compte admin par defaut : admin@mival.com / admin123")
    else:
        print("\n[ATTENTION] Certaines tables sont manquantes.")
        print("Verifiez les erreurs ci-dessus et re-executez le script.")


if __name__ == "__main__":
    main()


