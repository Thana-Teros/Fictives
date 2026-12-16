param([string]$Jdk=$env:JAVA_HOME,[string]$Maven='mvn.cmd',[string]$Deps,[string]$MavenRepo,[switch]$Offline)
$ErrorActionPreference='Stop'; $root=Split-Path $PSScriptRoot -Parent; Set-Location -LiteralPath $root
if(!$Jdk){throw 'Specify JDK 21 with -Jdk or JAVA_HOME.'}
$classes=Join-Path $root 'build\testClasses'
if(!$Deps){
    $Deps=Join-Path $root 'build\test-deps'; if(!$MavenRepo){$MavenRepo=Join-Path $root 'build\m2'}
    New-Item -ItemType Directory -Force $Deps,$MavenRepo|Out-Null
    $mavenArgs=@('-B','-ntp'); if($Offline){$mavenArgs+='-o'}
    & $Maven @mavenArgs -f tests/pom.xml "-Dmaven.repo.local=$MavenRepo" org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies "-DoutputDirectory=$Deps"
    if($LASTEXITCODE -ne 0){throw 'Maven dependency resolution failed.'}
}
New-Item -ItemType Directory -Force $Deps,"$classes\com\android\tools"|Out-Null
@"
android_resource_apk=apk/Fictives-test.apk
android_merged_manifest=AndroidManifest.xml
android_merged_resources=res
android_custom_package=ch.local.fictives
"@|Set-Content -Encoding ascii "$classes\com\android\tools\test_config.properties"
$depsShort=(New-Object -ComObject Scripting.FileSystemObject).GetFolder($Deps).ShortPath
$cp="$classes;$(Join-Path $root 'build\current\classes.jar');$depsShort\*"
& "$Jdk\bin\javac.exe" -proc:none -encoding UTF-8 -cp $cp -d $classes 'tests/FictivesTest.java'
if($LASTEXITCODE -ne 0){throw 'Test compilation failed.'}
& "$Jdk\bin\java.exe" "-Duser.home=$root\build\test-home" "-Drobolectric.dependency.dir=$depsShort" '-Drobolectric.usePreinstrumentedJars=false' -cp $cp org.junit.runner.JUnitCore ch.local.fictives.FictivesTest
if($LASTEXITCODE -ne 0){throw 'Fictives tests failed.'}
