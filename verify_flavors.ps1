#!/usr/bin/env pwsh
# Script de vérification - Support Android 6-15 avec Flavors

Write-Host "✅ VÉRIFICATION CONFIGURATION FLAVORS" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan

# 1. Vérifier minSdk = 23
Write-Host ""
Write-Host "1️⃣ Vérification minSdk..." -ForegroundColor Yellow
$buildGradle = Get-Content "app\build.gradle.kts" -Raw
if ($buildGradle -match "minSdk = 23") {
    Write-Host "   ✅ minSdk = 23 (supporte Android 6+)" -ForegroundColor Green
} else {
    Write-Host "   ❌ minSdk n'est pas 23!" -ForegroundColor Red
    exit 1
}

# 2. Vérifier les flavors
Write-Host ""
Write-Host "2️⃣ Vérification des flavors..." -ForegroundColor Yellow
if ($buildGradle -match 'create\("legacy"\)' -and $buildGradle -match 'create\("modern"\)') {
    Write-Host "   ✅ Flavor 'legacy' (API 23-25)" -ForegroundColor Green
    Write-Host "   ✅ Flavor 'modern' (API 26+)" -ForegroundColor Green
} else {
    Write-Host "   ❌ Flavors non configurés!" -ForegroundColor Red
    exit 1
}

# 3. Vérifier les dépendances conditionnelles
Write-Host ""
Write-Host "3️⃣ Vérification des dépendances..." -ForegroundColor Yellow
if ($buildGradle -match 'modernImplementation.*credentials' -and -not ($buildGradle -match 'implementation.*credentials')) {
    Write-Host "   ✅ Credentials seulement pour flavor 'modern'" -ForegroundColor Green
} else {
    Write-Host "   ⚠️ Vérifier que credentials est en 'modernImplementation'" -ForegroundColor Yellow
}

# 4. Vérifier les fichiers GoogleSignInHelper
Write-Host ""
Write-Host "4️⃣ Vérification des implémentations GoogleSignInHelper..." -ForegroundColor Yellow
$files = @(
    'app\src\main\java\com\example\mival\utils\GoogleSignInHelper.kt',
    'app\src\legacy\java\com\example\mival\utils\GoogleSignInHelper.kt',
    'app\src\modern\java\com\example\mival\utils\GoogleSignInHelper.kt'
)

foreach ($file in $files) {
    if (Test-Path $file) {
        $content = Get-Content $file
        if ($file -match "\\main\\") {
            Write-Host "   ✅ main/GoogleSignInHelper.kt (STUB)" -ForegroundColor Green
        } elseif ($file -match "\\legacy\\") {
            if ($content -match "Google Sign-In n'est pas disponible") {
                Write-Host "   ✅ legacy/GoogleSignInHelper.kt (API 23-25, Google Sign-In désactivé)" -ForegroundColor Green
            } else {
                Write-Host "   ⚠️ legacy/GoogleSignInHelper.kt devrait retourner un message d'erreur" -ForegroundColor Yellow
            }
        } elseif ($file -match "\\modern\\") {
            if ($content -match "androidx.credentials") {
                Write-Host "   ✅ modern/GoogleSignInHelper.kt (API 26+, avec credentials)" -ForegroundColor Green
            } else {
                Write-Host "   ⚠️ modern/GoogleSignInHelper.kt devrait utiliser credentials" -ForegroundColor Yellow
            }
        }
    } else {
        Write-Host "   ❌ Fichier manquant: $(Split-Path $file -Leaf)" -ForegroundColor Red
    }
}

# 5. Vérifier targetApi
Write-Host ""
Write-Host "5️⃣ Vérification AndroidManifest.xml..." -ForegroundColor Yellow
$manifest = Get-Content "app\src\main\AndroidManifest.xml" -Raw
if ($manifest -match 'tools:targetApi="34"') {
    Write-Host "   ✅ targetApi = 34" -ForegroundColor Green
} else {
    Write-Host "   ⚠️ Vérifier targetApi est à jour" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "✅ VÉRIFICATION TERMINÉE!" -ForegroundColor Green
Write-Host ""
Write-Host "Commandes disponibles:" -ForegroundColor Cyan
Write-Host "  .\gradlew buildLegacyDebug     # Build version API 23-25" -ForegroundColor Gray
Write-Host "  .\gradlew buildModernDebug      # Build version API 26+" -ForegroundColor Gray
Write-Host "  .\gradlew assembleRelease       # Build les 2 versions release" -ForegroundColor Gray
Write-Host ""
Write-Host "Voir GUIDE_FLAVORS.md pour plus d'infos" -ForegroundColor Cyan

