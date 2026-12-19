$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$d="$env:LOCALAPPDATA\WaterBuild"
$j=(Get-ChildItem "$d\jdk-17*" -Directory | Select-Object -First 1).FullName+"\bin"
$b="$d\android-14"
$android="$d\android-11\android.jar"
$s=$PSScriptRoot
$out=Join-Path $s 'WaterOS.apk'
$w=Join-Path $d ([guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $w,"$w\assets","$w\classes" | Out-Null
Push-Location $w
try {
 Copy-Item "$d\vosk\vosk-model-small-en-us-0.15" assets\model -Recurse
 foreach($abi in 'armeabi-v7a','arm64-v8a'){
   New-Item -ItemType Directory "lib\$abi" -Force | Out-Null
   foreach($dep in 'vosk','jna'){Copy-Item "$d\$dep\jni\$abi\*.so" "lib\$abi"}
 }
 & "$b\aapt.exe" package -f -M "$s\AndroidManifest.xml" -I $android -S "$s\res" -A assets -J . -m -F base.apk
 $sources=(Get-ChildItem "$s\src\*.java").FullName
 & "$j\javac.exe" -encoding UTF-8 -source 8 -target 8 -bootclasspath "$b\core-lambda-stubs.jar;$android" -cp "$d\vosk\classes.jar;$d\jna\classes.jar" -d classes org\water\home\R.java @sources
 & "$j\jar.exe" cf app.jar -C classes .
 & "$j\java.exe" -cp "$b\lib\d8.jar" com.android.tools.r8.D8 --min-api 30 --lib $android --output . app.jar "$d\vosk\classes.jar" "$d\jna\classes.jar"
 & "$j\jar.exe" uf base.apk classes.dex lib
 & "$b\zipalign.exe" -f 4 base.apk aligned.apk
 $key="$d\development.jks"
 if(!(Test-Path $key)){& "$j\keytool.exe" -genkeypair -keystore $key -alias water -storepass android -keypass android -keyalg RSA -validity 3650 -dname 'CN=WaterOS Development'}
 & "$j\java.exe" -jar "$b\lib\apksigner.jar" sign --ks $key --ks-pass pass:android --v4-signing-enabled false --out $out aligned.apk
 & "$j\java.exe" -jar "$b\lib\apksigner.jar" verify --verbose $out
} finally { Pop-Location }

