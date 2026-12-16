# Tests et livraison

## Version 0.1.0

- Compilation et vérification de la signature APK: réussies.
- Tests Robolectric: 3 réussis (ouverture de fiche depuis une notification; remplacement d’une notification de même identifiant et canal silencieux; groupe mixte).
- Galaxy S23 FE: non connecté via ADB. Installation et vérification visuelle sur appareil non effectuées.

## Version 0.2.0

- Compilation et vérification de la signature APK: réussies avec Android SDK 36 / build-tools 36.0.0 et JDK 21.
- Tests Robolectric: 4 réussis. Les tests de notifications sont toujours verts; le nouveau test vérifie le sélecteur Android (`ACTION_CHOOSER`), l’action `ACTION_SEND`, le type `text/plain` et le texte exact des trois exemples, liens inclus.
- Galaxy S23 FE: non connecté via ADB. Les notifications sur Android 16 / One UI 8.5 et la réception réelle du partage par une application destinataire restent à tester sur appareil. Le test Robolectric vérifie la charge utile avant transmission, pas le comportement de l’application destinataire.
- Aucun appareil présent dans `$env:PATH += "$env:ANDROID_HOME\platform-tools"
adb devices -l`; aucune application installée ni remplacée.

## Commandes PowerShell

Définir `ANDROID_HOME` vers un Android SDK contenant la plateforme 36 et les build-tools 36.0.0, ainsi que `JAVA_HOME` vers un JDK 21, puis compiler et tester:

```powershell
$env:ANDROID_HOME = 'C:\Android\Sdk'
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\build.ps1
.\tests\run.ps1
```

`tests\run.ps1` télécharge les dépendances de test déclarées dans `tests\pom.xml` avec Maven (`mvn.cmd` accessible dans le PATH). Pour installer sans remplacer une application existante, vérifier d’abord la connexion et l’identifiant:

```powershell
$env:PATH += "$env:ANDROID_HOME\platform-tools"
adb devices -l
adb shell pm list packages ch.local.fictives
adb install .\apk\Fictives-test.apk
```

`adb install` sans `-r` refuse le remplacement d’une application déjà présente. En cas de conflit de signature, ne pas désinstaller l’application existante; définir une variante dédiée avant de poursuivre.
