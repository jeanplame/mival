# 🔔 Guide d'Implémentation - Système de Notifications Push MIVAL

## Vue d'ensemble

Le système de notifications utilise :
- **Supabase Realtime** (WebSockets) pour les notifications en temps réel
- **NotificationCompat** pour les notifications système Android (heads-up)
- **PostgreSQL NOTIFY/LISTEN** pour déclencher les événements

Le flux est : **Backend (PostgreSQL NOTIFY) → Réaltime Supabase → App Android → Notification système**

---

## 📦 Dépendances ajoutées

```gradle
// Dans gradle/libs.versions.toml
supabase-realtime-kt = { group = "io.github.jan-tennert.supabase", name = "realtime-kt" }

// Dans app/build.gradle.kts
implementation(libs.supabase.realtime.kt)
```

---

## 🗄️ Structure de base de données

### Table `notifications` (à créer dans Supabase)

```sql
-- Créer la table notifications
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    type TEXT NOT NULL, -- 'message', 'activity', 'event', 'announcement'
    title TEXT NOT NULL,
    message TEXT NOT NULL,
    data_id UUID, -- Reference à l'activité, événement, etc
    sender_id UUID REFERENCES auth.users(id) ON DELETE SET NULL,
    sender_name TEXT,
    priority TEXT DEFAULT 'normal', -- 'high', 'normal', 'low'
    target_role VARCHAR(50), -- 'admin', 'user', 'all'
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Créer un index sur user_id pour les filtres
CREATE INDEX idx_notifications_user_id ON notifications(user_id);
CREATE INDEX idx_notifications_created_at ON notifications(created_at DESC);

-- Row Level Security (RLS) - Chacun voit ses propres notifications
ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can view their own notifications"
    ON notifications
    FOR SELECT
    USING (auth.uid() = user_id);

CREATE POLICY "Service role can insert notifications"
    ON notifications
    FOR INSERT
    WITH CHECK (auth.role() = 'service_role');

-- Trigger pour mettre à jour updated_at
CREATE OR REPLACE FUNCTION update_notifications_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER notifications_update_timestamp
BEFORE UPDATE ON notifications
FOR EACH ROW
EXECUTE FUNCTION update_notifications_updated_at();

-- Accorder les permissions
GRANT SELECT ON notifications TO authenticated;
GRANT INSERT ON notifications TO service_role;
GRANT UPDATE ON notifications TO authenticated;
```

---

## 📲 Côté Application Android

### 1. **Initialisation** (automatique)

L'application initialise automatiquement les canaux de notifications au démarrage dans `MivalApplication.onCreate()`.

### 2. **Architecture des notifications**

```
┌─────────────────────────────────────────┐
│         AppNotificationManager          │
│  (gère les notifications système)       │
│  - showMessageNotification()             │
│  - showActivityNotification()            │
│  - showEventNotification()               │
│  - showAnnouncementNotification()        │
└─────────────────────────────────────────┘
           ▲
           │ utilise
           │
┌─────────────────────────────────────────┐
│         NotificationService             │
│  (écoute les WebSockets Supabase)       │
│  - startListening()                      │
│  - stopListening()                       │
│  - displayNotification()                 │
└─────────────────────────────────────────┘
           ▲
           │ utilise Supabase Realtime
           │
┌─────────────────────────────────────────┐
│         SupabaseClient                  │
│  (WebSocket connection)                 │
└─────────────────────────────────────────┘
```

### 3. **Canaux de notifications**

L'app crée 3 canaux :
- **Admin notifications** - Pour les administrateurs (haute priorité)
- **User notifications** - Pour les utilisateurs réguliers  
- **Message notifications** - Pour les messages (style WhatsApp)

Tous ont :
- ✅ Son de notification
- ✅ Vibration (pattern de WhatsApp)
- ✅ Light (LED)
- ✅ Heads-up (Android 5.0+)

---

## 🔧 Backend - Déclencher les notifications

### Exemple 1 : Notifier à la publication d'une activité

```sql
-- Fonction pour notifier les utilisateurs à la création d'activité
CREATE OR REPLACE FUNCTION notify_activity_published(
    INOUT p_activity_id UUID,
    INOUT p_activity_title TEXT,
    INOUT p_activity_description TEXT
) AS $$
DECLARE
    v_notification_count INT := 0;
BEGIN
    -- Insérer les notifications pour chaque utilisateur
    INSERT INTO notifications (
        user_id,
        type,
        title,
        message,
        data_id,
        priority,
        target_role
    )
    SELECT
        id,
        'activity',
        'Nouvelle activité publiée',
        p_activity_description,
        p_activity_id,
        'normal',
        'all'
    FROM auth.users
    WHERE role IN ('authenticated', 'admin')
    ON CONFLICT DO NOTHING;

    -- Notifier via PostgreSQL NOTIFY
    PERFORM pg_notify('notifications_channel', json_build_object(
        'type', 'activity',
        'title', 'Nouvelle activité publiée',
        'message', p_activity_description,
        'data_id', p_activity_id::text
    )::text);
END;
$$ LANGUAGE plpgsql;

-- Appeler au moment de la publication
SELECT notify_activity_published(
    '550e8400-e29b-41d4-a716-446655440000'::UUID,
    'Conférence Supabase',
    'Une conférence sur Supabase aura lieu le 20 mars'
);
```

### Exemple 2 : Notifier les administrateurs de nouvelles adhésions

```sql
CREATE OR REPLACE FUNCTION notify_admin_new_membership(
    p_membership_id UUID,
    p_user_name TEXT
) AS $$
BEGIN
    -- Notifier tous les admins
    INSERT INTO notifications (
        user_id,
        type,
        title,
        message,
        data_id,
        priority,
        target_role
    )
    SELECT
        id,
        'announcement',
        'Nouvelle demande d\'adhésion',
        'Nouvelle demande de ' || p_user_name || ' à traiter',
        p_membership_id,
        'high', -- Priorité haute pour les admins
        'admin'
    FROM auth.users
    WHERE role = 'admin'
    ON CONFLICT DO NOTHING;

    -- Notifier via PostgreSQL NOTIFY
    PERFORM pg_notify('notifications_channel', json_build_object(
        'type', 'announcement',
        'title', 'Nouvelle demande d''adhésion',
        'message', 'De ' || p_user_name,
        'data_id', p_membership_id::text,
        'priority', 'high'
    )::text);
END;
$$ LANGUAGE plpgsql;
```

### Exemple 3 : Notifier un utilisateur spécifique

```sql
CREATE OR REPLACE FUNCTION notify_user_membership_decision(
    p_user_id UUID,
    p_decision TEXT, -- 'accepted' ou 'rejected'
    p_comment TEXT DEFAULT NULL
) AS $$
BEGIN
    INSERT INTO notifications (
        user_id,
        type,
        title,
        message,
        priority,
        target_role
    )
    VALUES (
        p_user_id,
        'announcement',
        CASE WHEN p_decision = 'accepted' 
            THEN 'Adhésion approuvée' 
            ELSE 'Adhésion refusée' 
        END,
        CASE WHEN p_decision = 'accepted'
            THEN 'Félicitations ! Votre demande d''adhésion a été approuvée.'
            ELSE 'Votre demande d''adhésion a été refusée.' || COALESCE(' ' || p_comment, '')
        END,
        CASE WHEN p_decision = 'accepted' THEN 'high' ELSE 'normal' END,
        'user'
    );

    -- Notifier l'utilisateur via WebSocket
    PERFORM pg_notify('notifications_channel_' || p_user_id::text, json_build_object(
        'type', 'announcement',
        'title', CASE WHEN p_decision = 'accepted' THEN 'Adhésion approuvée' ELSE 'Adhésion refusée' END,
        'message', CASE WHEN p_decision = 'accepted' 
            THEN 'Félicitations ! Votre demande a été approuvée.'
            ELSE 'Votre demande a été refusée.' || COALESCE(' ' || p_comment, '')
        END
    )::text);
END;
$$ LANGUAGE plpgsql;
```

---

## 🚀 Intégration pas à pas

### Dans votre Backend (Node.js/Python/etc):

**1. À la création d'une nouvelle activité:**
```sql
-- Appeler la fonction Supabase
SELECT notify_activity_published(
    NEW.id,
    NEW.title,
    NEW.description
);
```

**2. À l'approbation d'une adhésion:**
```sql
SELECT notify_user_membership_decision(
    p_user_id := (SELECT user_id FROM memberships WHERE id = $1),
    p_decision := 'accepted',
    p_comment := $2
);
```

---

## ✅ Permissions nécessaires dans Supabase

### Service Role (Backend)
```sql
-- Autoriser le service role à insérer des notifications
GRANT INSERT, SELECT ON notifications TO service_role;
```

### Authenticated Users
```sql
-- Les utilisateurs authentifiés peuvent voir leurs notifications
GRANT SELECT, UPDATE ON notifications TO authenticated;
```

---

## 🧪 Test des notifications

### 1. Via SQL directement dans Supabase Studio

```sql
-- Inserter une notification de test
INSERT INTO notifications (
    user_id,
    type,
    title,
    message,
    priority
) VALUES (
    (SELECT id FROM auth.users LIMIT 1),
    'message',
    'Test notification',
    'Ceci est un test des notifications push',
    'high'
);
```

### 2. Via PostMan

```bash
POST /rest/v1/notifications
Authorization: Bearer YOUR_SERVICE_ROLE_KEY
Content-Type: application/json

{
    "user_id": "user-uuid-here",
    "type": "activity",
    "title": "Nouvelle activité",
    "message": "Une nouvelle activité est disponible",
    "priority": "normal"
}
```

---

## 📋 Checklist de déploiement

- [ ] Table `notifications` créée dans Supabase
- [ ] RLS politique configurée
- [ ] Trigger `update_notifications_updated_at` créé
- [ ] Fonctions de notification créées
- [ ] Dépendances Gradle updatées
- [ ] MivalApplication initialise les canaux
- [ ] Permissions POST_NOTIFICATIONS ajoutées au manifest
- [ ] Test sur Android 13+ (POST_NOTIFICATIONS demandée)
- [ ] Test sur Android < 13 (notification silencieuse ou visible)

---

## 🔐 Sécurité

1. **RLS activé** - Les utilisateurs ne voient que leurs propres notifications
2. **Service Role utilisé** - Seul le backend peut insérer les notifications
3. **Validation** - Les types de notification sont validés côté app
4. **Audit** - Les notifications peuvent être tracées via `created_at` et `user_id`

---

## 🐛 Dépannage

### Notifications ne s'affichent pas
1. Vérifier que la table `notifications` existe
2. Vérifier que l'utilisateur est connecté (`isLoggedIn() == true`)
3. Vérifier les logs : `adb logcat | grep NotificationService`
4. Vérifier la permission `POST_NOTIFICATIONS` (Android 13+)

### WebSocket ne se connectent pas
1. Vérifier que Supabase Realtime est activé pour votre projet
2. Vérifier la connectivité réseau
3. Vérifier les logs : `adb logcat | grep NotificationService`

### Pas de son/vibration
1. Vérifier les paramètres système (mode silencieux, ne pas déranger)
2.Vérifier que les canaux sont correctement configurés
3. Tester sur une autre app de notification (ex: WhatsApp)

