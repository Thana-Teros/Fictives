# Tests et livraison

## Version 0.1.0

- Compilation et vérification de la signature APK: réussies.
- Tests Robolectric: 3 réussis (ouverture de fiche depuis une notification; remplacement d’une notification de même identifiant et canal silencieux; groupe mixte).
- Téléphone non connecté via ADB au moment de cette livraison; aucun essai appareil effectué alors.

## Version 0.2.0

- Compilation et signature de test réussies; quatre tests Robolectric réussis.
- Le premier essai sur le Galaxy a montré que la barre d’onglets était dessinée derrière la barre d’état et n’était pas accessible. L’archive exacte 0.2.0 a été vérifiée avant son remplacement; ce défaut est corrigé en 0.2.1.

## Version 0.2.1

- Compilation et signature APK réussies avec Android SDK 36 et JDK 21; manifeste vérifié (`versionCode 3`, `versionName 0.2.1`).
- Tests Robolectric: 4 réussis. Les scénarios de notifications sont toujours validés et les trois charges utiles de partage sont comparées à leur texte attendu.
- Galaxy S23 FE (SM-S711B), Android 16 / API 36: onglets accessibles après correction. Notification normale ID 42 visible sur le canal `normal`; notification ID 17 sur le canal silencieux, sans son; groupe mixte publié avec fiche, alarme et résumé (IDs 60, 61, 62).
- Le paquet `ch.local.fictives` était déjà installé en version 1.0, versionCode 1. Il n’a pas été remplacé et son horodatage d’installation/mise à jour est resté inchangé. Les essais ont utilisé la variante distincte `ch.local.fictives.testvariant`, version 0.2.1, pour laquelle l’autorisation de notifications a été accordée.
- Partage réel: le sélecteur Android a transmis l’exemple « texte et lien » au récepteur temporaire de test. Celui-ci a affiché le texte accentué, l’emoji et l’URL `https://example.com/demo/lieu`. Le récepteur temporaire a ensuite été désinstallé. Les variantes « texte seul » et « lien seul » ont été testées par Robolectric, pas chacune sur le téléphone.

## Commandes PowerShell

Définir `ANDROID_HOME` vers un Android SDK contenant la plateforme 36 et les build-tools 36.0.0, `JAVA_HOME` vers un JDK 21 et avoir Maven accessible dans le PATH pour les tests:

```powershell
$env:ANDROID_HOME = 'C:\Android\Sdk'
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:PATH += ";$env:ANDROID_HOME\platform-tools"
.\build.ps1
.\tests\run.ps1
```

Pour construire une variante à identifiant distinct quand `ch.local.fictives` est déjà installé, puis l’installer sans modifier ce paquet existant:

```powershell
.\build.ps1 -PackageName 'ch.local.fictives.testvariant' -OutputApk 'build\Fictives-testvariant.apk'
adb install .\build\Fictives-testvariant.apk
```

`adb install` sans `-r` refuse le remplacement si cette variante existe déjà. N’utiliser `adb install -r` que pour mettre à jour explicitement cette variante de test distincte.
