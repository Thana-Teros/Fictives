param([string]$Sdk=$env:ANDROID_HOME,[string]$Jdk=$env:JAVA_HOME,[string]$PackageName='ch.local.fictives',[string]$OutputApk)
$ErrorActionPreference='Stop'
if(!$Sdk){throw 'Specify Android SDK with -Sdk or ANDROID_HOME.'}
if(!$Jdk){throw 'Specify JDK 21 with -Jdk or JAVA_HOME.'}
$Tools=Join-Path $Sdk 'build-tools\36.0.0'; $Android=Join-Path $Sdk 'platforms\android-36\android.jar'
if(!(Test-Path $Android)){$Android=Join-Path $Sdk 'android-36\android.jar'; $Tools=Join-Path $Sdk 'android-16'}
if(!(Test-Path $Android)){throw "android.jar introuvable: $Android"}
function Run([string]$p,[string[]]$a){& $p @a;if($LASTEXITCODE -ne 0){throw "Échec $p ($LASTEXITCODE)"}}
New-Item -ItemType Directory -Force build,apk | Out-Null
$key=Join-Path $PSScriptRoot 'build\test.jks'
if(!(Test-Path $key)){Run (Join-Path $Jdk 'bin\keytool.exe') @('-genkeypair','-keystore',$key,'-alias','test','-storepass','android','-keypass','android','-keyalg','RSA','-keysize','3072','-validity','3650','-dname','CN=Fictives local test')}
$out=Join-Path $PSScriptRoot 'build\current'; New-Item -ItemType Directory -Force "$out\classes","$out\gen"|Out-Null
Run (Join-Path $Tools 'aapt2.exe') @('compile','--dir','res','-o',"$out\res.zip")
Run (Join-Path $Tools 'aapt2.exe') @('link','--manifest','AndroidManifest.xml','--rename-manifest-package',$PackageName,'-I',$Android,'--java',"$out\gen",'-o',"$out\base.apk","$out\res.zip")
$sources=@(Get-ChildItem "$PSScriptRoot\src","$out\gen" -Recurse -Filter *.java|% FullName)
Run (Join-Path $Jdk 'bin\javac.exe') (@('-encoding','UTF-8','--release','8','-Xlint:-options','-classpath',$Android,'-d',"$out\classes")+$sources)
Run (Join-Path $Jdk 'bin\jar.exe') @('cf',"$out\classes.jar",'-C',"$out\classes",'.')
Run (Join-Path $Jdk 'bin\java.exe') @('-cp',(Join-Path $Tools 'lib\d8.jar'),'com.android.tools.r8.D8','--min-api','34','--lib',$Android,'--output',$out,"$out\classes.jar")
Run (Join-Path $Jdk 'bin\jar.exe') @('uf',"$out\base.apk",'-C',$out,'classes.dex')
Run (Join-Path $Tools 'zipalign.exe') @('-f','4',"$out\base.apk","$out\aligned.apk")
$apk=$OutputApk
if(!$apk){$apk=Join-Path $PSScriptRoot 'apk\Fictives-test.apk'}
elseif(![IO.Path]::IsPathRooted($apk)){$apk=Join-Path $PSScriptRoot $apk}
New-Item -ItemType Directory -Force (Split-Path $apk -Parent)|Out-Null
Run (Join-Path $Jdk 'bin\java.exe') @('-jar',(Join-Path $Tools 'lib\apksigner.jar'),'sign','--ks',$key,'--ks-pass','pass:android','--v4-signing-enabled','false','--out',$apk,"$out\aligned.apk")
Run (Join-Path $Jdk 'bin\java.exe') @('-jar',(Join-Path $Tools 'lib\apksigner.jar'),'verify','--verbose',$apk)
Get-FileHash $apk -Algorithm SHA256
