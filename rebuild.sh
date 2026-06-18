#!/bin/bash
# Script de nettoyage et reconstruction du projet Mival
# Ceci résout les problèmes de compatibilité Android 8-14

echo "🧹 Nettoyage du projet Mival..."
./gradlew clean

echo "📦 Reconstruction du projet..."
./gradlew build

echo "✅ Reconstruction terminée!"
echo ""
echo "Pour tester sur un appareil:"
echo "  adb install app/build/outputs/apk/release/app-release.apk"
echo ""
echo "Pour voir les logs:"
echo "  adb logcat | grep -E 'CompatibilityDiag|GoogleSignInHelper|MivalCrash'"

