#!/bin/bash
# Script de test pour vérifier les corrections de compatibilité Android

echo "🧪 TESTS DE COMPATIBILITÉ ANDROID"
echo "=================================="
echo ""

# 1. Vérifier que le minSdk est bien 26
echo "✓ Vérification du minSdk..."
if grep -q "minSdk = 26" app/build.gradle.kts; then
    echo "  ✅ minSdk correctly set to 26"
else
    echo "  ❌ ERROR: minSdk is not 26!"
    exit 1
fi

# 2. Vérifier que les fichiers de diagnostic existent
echo ""
echo "✓ Vérification des utilitaires de compatibilité..."
if [ -f "app/src/main/java/com/example/mival/utils/AndroidCompatibilityHelper.kt" ]; then
    echo "  ✅ AndroidCompatibilityHelper exists"
else
    echo "  ❌ AndroidCompatibilityHelper missing!"
    exit 1
fi

if [ -f "app/src/main/java/com/example/mival/utils/CompatibilityDiagnostic.kt" ]; then
    echo "  ✅ CompatibilityDiagnostic exists"
else
    echo "  ❌ CompatibilityDiagnostic missing!"
    exit 1
fi

# 3. Vérifier que GoogleSignInHelper a les vérifications API
echo ""
echo "✓ Vérification de GoogleSignInHelper..."
if grep -q "Build.VERSION.SDK_INT < MIN_API_LEVEL" app/src/main/java/com/example/mival/utils/GoogleSignInHelper.kt; then
    echo "  ✅ API level check in GoogleSignInHelper"
else
    echo "  ❌ API level check missing!"
    exit 1
fi

# 4. Vérifier que LinkageError est géré
if grep -q "LinkageError" app/src/main/java/com/example/mival/utils/GoogleSignInHelper.kt; then
    echo "  ✅ LinkageError handling in GoogleSignInHelper"
else
    echo "  ❌ LinkageError handling missing!"
    exit 1
fi

# 5. Vérifier AndroidManifest.xml
echo ""
echo "✓ Vérification d'AndroidManifest.xml..."
if grep -q "tools:targetApi=\"34\"" app/src/main/AndroidManifest.xml; then
    echo "  ✅ targetApi correctly updated"
else
    echo "  ❌ targetApi not updated!"
    exit 1
fi

echo ""
echo "=================================="
echo "✅ TOUS LES TESTS PASSENT!"
echo "=================================="
echo ""
echo "Prêt à reconstruire avec: ./gradlew clean build"

