param([ValidateSet('Debug','Release')][string]$Variant='Debug')
$ErrorActionPreference='Stop'
$project = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot 'Setup-Signing.ps1')
if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to JDK 17 (recommended).' }
$sdk = if($env:ANDROID_SDK_ROOT){$env:ANDROID_SDK_ROOT} elseif($env:ANDROID_HOME){$env:ANDROID_HOME} else {Join-Path $env:LOCALAPPDATA 'Android\Sdk'}
if(-not (Test-Path (Join-Path $sdk 'platforms\android-35\android.jar'))){throw 'Install Android SDK Platform 35 and Build Tools 35.0.0 using SDK Manager.'}
$env:ANDROID_HOME=$sdk
$env:ANDROID_SDK_ROOT=$sdk
$gradleVer='8.9'
$cache=Join-Path $HOME '.fotoguard-tools'
New-Item -ItemType Directory -Force $cache | Out-Null
$zip=Join-Path $cache "gradle-$gradleVer-bin.zip"
$gradle=Join-Path $cache "gradle-$gradleVer\bin\gradle.bat"
if(-not (Test-Path $gradle)){
    $url="https://services.gradle.org/distributions/gradle-$gradleVer-bin.zip"
    $expected=(Invoke-RestMethod "$url.sha256").ToString().Trim().ToLowerInvariant()
    if($expected -notmatch '^[a-f0-9]{64}$'){throw 'Invalid official Gradle SHA-256'}
    if(-not (Test-Path $zip)){Invoke-WebRequest -UseBasicParsing $url -OutFile $zip}
    if((Get-FileHash $zip -Algorithm SHA256).Hash.ToLowerInvariant() -ne $expected){throw 'Gradle distribution checksum mismatch.'}
    Expand-Archive -LiteralPath $zip -DestinationPath $cache -Force
}
Push-Location $project
try {
    & $gradle ":app:assemble$Variant"
    if($LASTEXITCODE -ne 0){throw 'Gradle build failed.'}
    $name=$Variant.ToLowerInvariant()
    $apk=Join-Path $project "app\build\outputs\apk\$name\app-$name.apk"
    if(-not (Test-Path $apk)){throw 'APK not found.'}
    $apksigner=Join-Path $sdk 'build-tools\35.0.0\apksigner.bat'
    if(-not (Test-Path $apksigner)){throw 'Install Android SDK Build Tools 35.0.0.'}
    $signingHome=if($env:FOTOGUARD_SIGNING_HOME){$env:FOTOGUARD_SIGNING_HOME}else{Join-Path $HOME '.fotoguard-signing'}
    $expected=(Get-Content (Join-Path $signingHome 'certificate.sha256') -Raw).Trim().ToLowerInvariant()
    $verification = & $apksigner verify --verbose --print-certs $apk
    if($LASTEXITCODE -ne 0){throw 'Invalid APK signature'}
    $line=$verification | Where-Object { $_ -match 'Signer #1 certificate SHA-256 digest:' } | Select-Object -First 1
    if(-not $line){throw 'Certificate fingerprint not returned.'}
    $actual=($line -split ':',2)[1].Trim().ToLowerInvariant()
    if($actual -ne $expected){throw 'Wrong signing certificate. Do not install APK!'}
    $hash=(Get-FileHash $apk -Algorithm SHA256).Hash.ToLowerInvariant()
    Set-Content -LiteralPath "$apk.sha256" -Value "$hash  app-$name.apk" -Encoding ASCII
    Write-Host "APK: $apk"
    Write-Host "APK SHA-256: $hash"
    Write-Host "Verified certificate SHA-256: $actual"
} finally {Pop-Location}
