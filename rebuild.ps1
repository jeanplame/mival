# Script de nettoyage et reconstruction du projet Mival (Windows)
# Ceci résout les problèmes de compatibilité Android 8-14

Write-Host "🧹 Nettoyage du projet Mival..." -ForegroundColor Yellow
& .\gradlew clean

Write-Host ""
Write-Host "📦 Reconstruction du projet..." -ForegroundColor Cyan
& .\gradlew build

Write-Host ""
Write-Host "✅ Reconstruction terminée!" -ForegroundColor Green
Write-Host ""
Write-Host "Pour tester sur un appareil:" -ForegroundColor Cyan
Write-Host "  adb install app\build\outputs\apk\release\app-release.apk"
Write-Host ""
Write-Host "Pour voir les logs:" -ForegroundColor Cyan
Write-Host "  adb logcat | findstr /C:""CompatibilityDiag"" /C:""GoogleSignInHelper"" /C:""MivalCrash"""

