# Script de test pour vérifier les corrections de compatibilité Android (Windows)

Write-Host "🧪 TESTS DE COMPATIBILITÉ ANDROID" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

# 1. Vérifier que le minSdk est bien 26
Write-Host "✓ Vérification du minSdk..." -ForegroundColor Yellow
$buildGradleContent = Get-Content "app\build.gradle.kts" -Raw
if ($buildGradleContent -match "minSdk = 26") {
    Write-Host "  ✅ minSdk correctly set to 26" -ForegroundColor Green
} else {
    Write-Host "  ❌ ERROR: minSdk is not 26!" -ForegroundColor Red
    exit 1
}

# 2. Vérifier que les fichiers de diagnostic existent
Write-Host ""
Write-Host "✓ Vérification des utilitaires de compatibilité..." -ForegroundColor Yellow
$files = @(
    "app\src\main\java\com\example\mival\utils\AndroidCompatibilityHelper.kt",
    "app\src\main\java\com\example\mival\utils\CompatibilityDiagnostic.kt"
)

foreach ($file in $files) {
    if (Test-Path $file) {
        Write-Host "  ✅ $(Split-Path $file -Leaf) exists" -ForegroundColor Green
    } else {
        Write-Host "  ❌ $(Split-Path $file -Leaf) missing!" -ForegroundColor Red
        exit 1
    }
}

# 3. Vérifier que GoogleSignInHelper a les vérifications API
Write-Host ""
Write-Host "✓ Vérification de GoogleSignInHelper..." -ForegroundColor Yellow
$googleHelperContent = Get-Content "app\src\main\java\com\example\mival\utils\GoogleSignInHelper.kt" -Raw

if ($googleHelperContent -match "MIN_API_LEVEL") {
    Write-Host "  ✅ API level check in GoogleSignInHelper" -ForegroundColor Green
} else {
    Write-Host "  ❌ API level check missing!" -ForegroundColor Red
    exit 1
}

if ($googleHelperContent -match "LinkageError") {
    Write-Host "  ✅ LinkageError handling in GoogleSignInHelper" -ForegroundColor Green
} else {
    Write-Host "  ❌ LinkageError handling missing!" -ForegroundColor Red
    exit 1
}

# 4. Vérifier AndroidManifest.xml
Write-Host ""
Write-Host "✓ Vérification d'AndroidManifest.xml..." -ForegroundColor Yellow
$manifestContent = Get-Content "app\src\main\AndroidManifest.xml" -Raw
if ($manifestContent -match 'tools:targetApi="34"') {
    Write-Host "  ✅ targetApi correctly updated" -ForegroundColor Green
} else {
    Write-Host "  ❌ targetApi not updated!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "✅ TOUS LES TESTS PASSENT!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Prêt à reconstruire avec: .\gradlew clean build" -ForegroundColor Cyan


