param([switch]$Initialize)
$ErrorActionPreference = 'Stop'
$root = if ($env:FOTOGUARD_SIGNING_HOME) { $env:FOTOGUARD_SIGNING_HOME } else { Join-Path $HOME '.fotoguard-signing' }
$key = Join-Path $root 'fotoguard.p12'
$prop = Join-Path $root 'signing.properties'
$pin = Join-Path $root 'certificate.sha256'
$cert = Join-Path $root 'certificate.der'
$keytool = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\keytool.exe' } else { 'keytool.exe' }
function Assert-Exit { if ($LASTEXITCODE -ne 0) { throw "keytool failed ($LASTEXITCODE)" } }
if (-not (Test-Path $root)) {
    if (-not $Initialize) { throw 'No signing identity. For a NEW app only, run Setup-Signing.ps1 -Initialize. For an update restore the existing signing backup.' }
    New-Item -ItemType Directory -Path $root | Out-Null
    # Restrict the secret directory to the current Windows identity.
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent().Name
    & icacls.exe $root /inheritance:r /grant:r "${identity}:(OI)(CI)F" | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Could not restrict signing directory ACL.' }
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    $random = New-Object byte[] 32
    try { $rng.GetBytes($random) } finally { $rng.Dispose() }
    $password = -join ($random | ForEach-Object { $_.ToString('x2') })
    $env:FG_KEY_PASSWORD = $password
    try {
        # keytool reads password from process environment, not command line.
        & $keytool -genkeypair -alias fotoguard -keyalg RSA -keysize 3072 -validity 12000 -storetype PKCS12 -keystore $key -storepass:env FG_KEY_PASSWORD -keypass:env FG_KEY_PASSWORD -dname 'CN=FotoGuard, O=parip69, C=DE'
        Assert-Exit
        Set-Content -LiteralPath $prop -Value "password=$password" -Encoding ASCII
        & $keytool -exportcert -alias fotoguard -keystore $key -storepass:env FG_KEY_PASSWORD -file $cert
        Assert-Exit
        Set-Content -LiteralPath $pin -Value (Get-FileHash -LiteralPath $cert -Algorithm SHA256).Hash.ToLowerInvariant() -Encoding ASCII
    } finally { Remove-Item Env:FG_KEY_PASSWORD -ErrorAction SilentlyContinue }
}
if (-not ((Test-Path $key) -and (Test-Path $prop) -and (Test-Path $pin))) {
    throw 'Signing identity incomplete. Restore the original backup. Never regenerate automatically.'
}
$password = ((Get-Content -LiteralPath $prop | Where-Object { $_ -match '^password=' }) -replace '^password=','')
if (-not ($password -match '^[0-9a-f]{64}$')) { throw 'Invalid signing password file.' }
$tmp = Join-Path $root ("verify-"+[Guid]::NewGuid().ToString()+".der")
$env:FG_KEY_PASSWORD = $password
try {
    & $keytool -exportcert -alias fotoguard -keystore $key -storepass:env FG_KEY_PASSWORD -file $tmp
    Assert-Exit
    $actual = (Get-FileHash -LiteralPath $tmp -Algorithm SHA256).Hash.ToLowerInvariant()
    $expected = (Get-Content -LiteralPath $pin -Raw).Trim().ToLowerInvariant()
    if ($actual -ne $expected) { throw 'SIGNING CERTIFICATE MISMATCH. Build blocked.' }
    Write-Host "Stable certificate SHA-256: $actual"
    Write-Host "Back up this private directory offline: $root"
} finally { Remove-Item Env:FG_KEY_PASSWORD -ErrorAction SilentlyContinue; Remove-Item $tmp -ErrorAction SilentlyContinue }
