# Fictives

Application Android autonome qui prépare des données fictives pour les essais locaux. Elle n’intègre aucun service ni application tierce, ne demande pas de compte et ne contient aucun accès au réseau ou mécanisme de télémétrie.

La version 0.1.0 reprend le module `Fictives/` du dépôt local PingTuck (anciennement Reporter-Android), sans importer son historique Git. La seule modification de compilation apportée à la reprise est le `versionName` Android. Le script `build.ps1` compile ce module seul avec Android SDK 36 / build-tools 36.0.0 et JDK 21 fournis par l’environnement (`ANDROID_HOME`, `JAVA_HOME`). Il crée une clé de test locale ignorée par Git. Les sources de l’application sont dans `src/`, ses ressources dans `res/` et son manifeste à la racine.

Depuis la 0.2.0, l’application présente deux onglets: **Notifications** conserve les scénarios historiques; **Notes** propose trois textes de démonstration partageables via le sélecteur Android standard. Les seuls liens sont des URL `example.com` réservées à la démonstration.

```powershell
$env:ANDROID_HOME = 'C:\Android\Sdk'
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
.\build.ps1
.\tests\run.ps1
```
