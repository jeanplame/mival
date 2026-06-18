#!/usr/bin/env pwsh
Write-Host "`n✅ Démarrage de la compilation du flavor LEGACY..." -ForegroundColor Green
Write-Host "============================================`n"

cd C:\Users\jeanm\StudioProjects\mival
.\gradlew clean assembleLegacyDebug 2>&1 | Tee-Object -Variable buildOutput | Select-Object -Last 100

# Vérifier résultat
if(Test-Path "C:\Users\jeanm\StudioProjects\mival\app\build\outputs\apk\legacy\debug\app-legacy-debug.apk") {
    $apk = Get-Item "C:\Users\jeanm\StudioProjects\mival\app\build\outputs\apk\legacy\debug\app-legacy-debug.apk"
    Write-Host "`n✅ SUCCÈS! APK legacy généré" -ForegroundColor Green
    Write-Host "   Nom: $($apk.Name)"
    Write-Host "   Taille: $([math]::Round($apk.Length/1024/1024,2)) MB"
} else {
    Write-Host "`n❌ Compilation échouée"  -ForegroundColor Red
    Write-Host ($buildOutput[-20..-1] | Out-String)
}

