# Builds Petit-Suivi.apk with the bare SDK tools (no Gradle).
$ErrorActionPreference = 'Stop'
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }; $bt = "$sdk\build-tools\35.0.0"; $jar = "$sdk\platforms\android-35\android.jar"
Set-Location $PSScriptRoot
# CI passes the tag (v1.4 -> 1.4) and an ever-increasing code; the updater compares versionName to the latest release.
$vn = if ($env:VERSION_NAME) { $env:VERSION_NAME -replace '^v','' } else { '0' }
$vc = if ($env:VERSION_CODE) { $env:VERSION_CODE } else { '1' }
Remove-Item -Recurse -Force build -ErrorAction SilentlyContinue; New-Item -ItemType Directory build\classes | Out-Null
& "$bt\aapt2" compile --dir res -o build\res.zip; if ($LASTEXITCODE) { throw "build step failed" }
& "$bt\aapt2" link -o build\app.apk -I $jar --manifest AndroidManifest.xml -A assets build\res.zip --java build\gen --min-sdk-version 26 --target-sdk-version 34 --version-code $vc --version-name $vn; if ($LASTEXITCODE) { throw "build step failed" }
javac -nowarn -source 8 -target 8 -bootclasspath $jar -d build\classes (Get-ChildItem -Recurse src,build\gen -Filter *.java).FullName; if ($LASTEXITCODE) { throw "build step failed" }
& "$bt\d8.bat" --release --min-api 26 --lib $jar --output build (Get-ChildItem -Recurse build\classes -Filter *.class).FullName; if ($LASTEXITCODE) { throw "build step failed" }
Push-Location build; & "$bt\aapt" add app.apk classes.dex | Out-Null; Pop-Location; if ($LASTEXITCODE) { throw "build step failed" }
& "$bt\zipalign" -f 4 build\app.apk build\aligned.apk; if ($LASTEXITCODE) { throw "build step failed" }
$ks = if ($env:KEYSTORE) { $env:KEYSTORE } else { "$env:USERPROFILE\.android\debug.keystore" }
if (!(Test-Path $ks)) { keytool -genkeypair -keystore $ks -storepass android -keypass android -alias androiddebugkey -keyalg RSA -validity 10000 -dname "CN=Android Debug" }
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:android --out Petit-Suivi.apk build\aligned.apk; if ($LASTEXITCODE) { throw "build step failed" }
"OK -> $PSScriptRoot\Petit-Suivi.apk"
