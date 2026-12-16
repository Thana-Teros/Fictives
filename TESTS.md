## Version 0.2.2

- Compilation et signature APK réussies avec Android SDK 36 et JDK 21; manifeste vérifié (`versionCode 4`, `versionName 0.2.2`). APK standard: SHA-256 `CE6E56CC9EC7DB7575DFE04FD49BAB041F0F8D4FE4C8CDE5F27ACDAB6E215CD5`.
- Tests Robolectric: 5 réussis, incluant les scénarios de notifications, les trois contenus partagés, le sélecteur Android, le changement d’onglet et le déplacement de la barre.
- Galaxy S23 FE (SM-S711B), Android 16 / API 36, variante distincte `ch.local.fictives.testvariant`: lancement réussi; rail vertical vérifié à gauche et à droite. Le choix droite a persisté après relancement de l’activité. L’onglet Notes s’affiche.
- Sélecteur Android ouvert sur le téléphone pour les trois exemples. Les aperçus ont affiché le texte avec accents/emoji, l’URL `https://example.com/demo/note-42` et l’exemple combiné avec `https://example.com/demo/lieu`. Une application destinataire dédiée n’a pas été réinstallée pour cette version; le transfert vers le récepteur temporaire avait été vérifié en 0.2.1.
- L’application déjà installée `ch.local.fictives` est restée en version 1.0, versionCode 1; ses heures d’installation et de mise à jour sont identiques avant et après l’essai. Seule la variante distincte a été mise à jour.
- Archive exacte 0.2.1 vérifiée avant remplacement: SHA-256 `755F4E8966054B34D628BFBA0303595D61842A0E8D10CCB8449F2A1AD777BB60`.

## Version 0.2.3

- Compilation avec le SDK partagé Android 36 / build-tools 36.0.0 et le JDK partagé 21; signature APK v3 vérifiée. Manifeste: `versionCode 5`, `versionName 0.2.3`; APK SHA-256 `1DB6019B8C80B1F56EBFD1F21B5A11E68BB373AF1C56BCA338E075583EF2AEF2`.
- Tests Robolectric: 5 réussis. Ressources VectorDrawable adaptatives couleur et monochrome compilées avec l’application.
- Exports couleur, fond, premier plan transparent et monochrome: 1024 × 1024 px; dimensions et transparence vérifiées. Prévisualisations des masques rond/carré arrondi et des rendus 48 × 48 px examinées; le carré d’échantillon reste séparé de la fiole.
- Aucun APK livré n’a été écrasé avant l’archivage: l’APK 0.2.2 exact a été copié et son empreinte SHA-256 `CE6E56CC9EC7DB7575DFE04FD49BAB041F0F8D4FE4C8CDE5F27ACDAB6E215CD5` correspond à l’archive.
- Aucun essai sur téléphone effectué pour cette livraison; aucune application installée ou donnée d’appareil n’a été touchée.

## Commandes PowerShell

Depuis la racine de Fictives, activer d’abord les outils partagés dans la session PowerShell. Maven doit aussi être disponible pour `tests/run.ps1`:

```powershell
. ..\.Utilitaires\Activer-Android.ps1
$verificationApk = Join-Path $PWD 'build\Fictives-sdk-check.apk'
.\build.ps1 -OutputApk $verificationApk
.\tests\run.ps1
adb install .\apk\Fictives-test.apk
```

Pour construire une variante à identifiant distinct quand `ch.local.fictives` est déjà installé, puis l’installer sans modifier ce paquet existant:

```powershell
.\build.ps1 -PackageName 'ch.local.fictives.testvariant' -OutputApk 'build\Fictives-testvariant.apk'
adb install .\build\Fictives-testvariant.apk
```

`adb install` sans `-r` refuse le remplacement si cette variante existe déjà. N’utiliser `adb install -r` que pour mettre à jour explicitement cette variante de test distincte.
