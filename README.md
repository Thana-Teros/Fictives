# Provenance et compilation

La version 0.1.0 reprend à l’identique le module `Fictives/` de `Thana-Teros/PingTuck` (ancien nom du dossier Reporter-Android) au commit local de départ. Seuls les fichiers du module nécessaires à l’application ont été repris (`src`, `res`, manifeste). Aucun historique Git ni code des applications testées n’est importé. Ajustement indispensable: le manifeste porte `versionName=0.1.0`; le script `build.ps1` compile le module dans ce dépôt en utilisant un SDK/JDK Android installés séparément ou via `ANDROID_HOME` et `JAVA_HOME`.

# Fictives

Application Android générique de génération de données fictives pour les tests.
