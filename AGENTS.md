# Flux de versionnement Fictives

Fictives est un projet Android autonome. L’historique Reporter-Android/PingTuck est une source de provenance uniquement; ne jamais y modifier ni y pousser les changements Fictives.

Pour chaque livraison: recopier l’APK exact de la version précédente vers `apk/archives/Fictives-<version>-test.apk` et vérifier son SHA-256 avant de remplacer l’APK courant; incrémenter `versionName` et `versionCode`; compiler avec `.\\build.ps1`; lancer les tests et noter résultats, liens et SHA-256 dans `VERSIONS.md` et `TESTS.md`; valider; créer le tag annoté `v<version>`; pousser commit, tag et archive vers le dépôt privé `https://github.com/Thana-Teros/Fictives.git`; vérifier commit, tag, archive et visibilité privée sur GitHub. Aucun force-push, APK reconstitué en guise d’archive, publication publique, secret ou clé privée dans Git.
