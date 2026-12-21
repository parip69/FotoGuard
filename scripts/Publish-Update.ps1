param([switch]$VerifyOnly)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$repo = 'parip69/FotoGuard'
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { 'C:\AndroidSDK' }
$env:ANDROID_HOME = $sdk
$tools = Join-Path $sdk 'build-tools\35.0.0'
function Assert-Success([string]$step) {
    if ($LASTEXITCODE -ne 0) { throw "$step fehlgeschlagen" }
}
$config = Get-Content app/build.gradle.kts -Raw
$version = [regex]::Match($config,'versionName = "(\d+\.\d+\.\d+)"').Groups[1].Value
$code = [regex]::Match($config,'versionCode = (\d+)').Groups[1].Value
if (!$version -or !$code) { throw 'Version fehlt' }
$tag = "v$version"
$base = "https://github.com/$repo/releases/download/$tag"
$dir = 'Entwicklung/APK'
$apk = "$dir/DupliManager-$tag.apk"
$legacy = "$dir/FotoGuard-$tag.apk"
if (!$VerifyOnly) {
    git fetch origin main
    Assert-Success 'Fetch'
    if ((git branch --show-current) -ne 'main' -or (git status --porcelain) -or
        (git rev-parse HEAD) -ne (git rev-parse origin/main)) { throw 'Sauberes synchronisiertes main erforderlich' }
    $commit = git rev-parse HEAD
    $previous = gh api "repos/$repo/releases/latest" --jq .tag_name
    Assert-Success 'Releaseabfrage'
    if ([version]$version -le [version]$previous.TrimStart('v')) { throw 'Versionsnummer erhoehen' }
    $oldConfig = git show "${previous}:app/build.gradle.kts"
    Assert-Success 'Vorversion'
    $oldCode = [regex]::Match(($oldConfig -join " "),'versionCode = (\d+)').Groups[1].Value
    if (!$oldCode -or [int]$code -le [int]$oldCode) { throw 'versionCode erhoehen' }
    & .\gradlew.bat :app:assembleRelease --console=plain
    Assert-Success 'Build'
    if ((git status --porcelain) -or (git rev-parse HEAD) -ne $commit) { throw 'Quellstand geaendert' }
    New-Item -ItemType Directory -Force $dir | Out-Null
    $source = 'app/build/outputs/apk/release/app-release.apk'
} else { $source = $apk }
$cert = & "$tools/apksigner.bat" verify --print-certs $source
Assert-Success 'APK-Signatur'
$pin = (Get-Content docs/SIGNING-CERTIFICATE.sha256 -Raw).Trim()
if ($cert -notcontains "Signer #1 certificate SHA-256 digest: $pin") { throw 'Zertifikat falsch' }
$info = & "$tools/aapt.exe" dump badging $source
Assert-Success 'APK-Metadaten'
if (!$info[0].StartsWith("package: name='de.parip69.fotoguard' versionCode='$code' versionName='$version'")) { throw 'APK-Metadaten falsch' }
$hash = (Get-FileHash $source).Hash.ToLowerInvariant()
if (!$VerifyOnly) {
    foreach ($path in @($apk,$legacy)) {
        Copy-Item $source $path
        Set-Content "$path.sha256" "$hash  $(Split-Path $path -Leaf)" -Encoding ascii
    }
    gh release create $tag $apk "$apk.sha256" $legacy "$legacy.sha256" --repo $repo --target $commit --latest --title "DupliManager $tag" --notes "Signierte Android-APK. Beide Dateinamen enthalten dieselbe Version fuer neue und bestehende Installationen."
    Assert-Success 'Release'
}
for ($i=0; $i -lt 12; $i++) {
    $release = Invoke-RestMethod "https://api.github.com/repos/$repo/releases/latest" -Headers @{'Cache-Control'='no-cache'}
    if ($release.tag_name -eq $tag) { break }
    Start-Sleep -Seconds 5
}
if ($release.tag_name -ne $tag) { throw 'Latest stimmt nicht' }
New-Item -ItemType Directory -Force build/update-check | Out-Null
foreach ($path in @($legacy,$apk)) {
    $name = Split-Path $path -Leaf
    if ($release.assets.name -notcontains $name -or $release.assets.name -notcontains "$name.sha256") { throw "Asset fehlt: $name" }
    curl.exe --retry 2 -fsSL "$base/$name" -o "build/update-check/$name"
    Assert-Success 'Download'
    if ((Get-FileHash "build/update-check/$name").Hash -ne $hash) { throw 'Download falsch' }
    $checksum = curl.exe --retry 2 -fsSL "$base/$name.sha256"
    Assert-Success 'Pruefsumme'
    if ($checksum -ne "$hash  $name") { throw 'Pruefsumme falsch' }
    Write-Output "PASS $base/$name"
}
