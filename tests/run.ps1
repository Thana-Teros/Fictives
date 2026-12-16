param([string]$Jdk=$env:JAVA_HOME,[string]$Sdk)
$ErrorActionPreference='Stop'; $root=Split-Path $PSScriptRoot -Parent; Set-Location -LiteralPath $root
if(!$Sdk){$Sdk=Join-Path $root '..\PingTuck\.android-local'}
if(!$Jdk){$Jdk=(Get-ChildItem (Join-Path $Sdk 'jdk-21*') -Directory|Select-Object -First 1).FullName}
$classes=Join-Path $root 'build\testClasses'; New-Item -ItemType Directory -Force "$classes\com\android\tools"|Out-Null
$deps=Join-Path $Sdk 'deps'; $latest=Join-Path $root 'build\current\classes.jar'
@"
android_resource_apk=apk/Fictives-test.apk
android_merged_manifest=AndroidManifest.xml
android_merged_resources=res
android_custom_package=ch.local.fictives
"@|Set-Content -Encoding ascii "$classes\com\android\tools\test_config.properties"
$depsShort=(New-Object -ComObject Scripting.FileSystemObject).GetFolder($deps).ShortPath
$cp="$classes;$latest;$depsShort\*"
& "$Jdk\bin\javac.exe" -proc:none -encoding UTF-8 -cp $cp -d $classes 'tests/FictivesTest.java'; if($LASTEXITCODE -ne 0){throw 'Échec de compilation des tests'}
& "$Jdk\bin\java.exe" "-Duser.home=$Sdk\user" "-Drobolectric.dependency.dir=$depsShort" '-Drobolectric.usePreinstrumentedJars=false' -cp $cp org.junit.runner.JUnitCore ch.local.fictives.FictivesTest
if($LASTEXITCODE -ne 0){throw 'Échec des tests'}



