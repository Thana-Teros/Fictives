# Fictives

**Fictives prépare des notifications, notes et liens fictifs pour tester des applications Android.** C’est une application autonome : elle n’intègre aucune application testée et n’a besoin ni de compte, ni de cloud, ni de connexion réseau, ni de télémétrie.

<p align="center">
  <img src="assets/launcher/Fictives-icon-color.png" width="160" alt="Icône Fictives : fiole crème et échantillon ambre sur fond cacao">
</p>

> Version de test actuelle : **0.2.3** · `versionCode` **5** · Android **14 ou supérieur**

## Ce que vous pouvez tester

### Notifications

L’onglet **Notifications** permet de créer des notifications locales fictives, notamment :

- une notification normale et une notification silencieuse ;
- une notification de type appel ou alarme ;
- une notification persistante ;
- des groupes simples ou mixtes.

Touchez une notification pour ouvrir sa fiche de détail fictive. Sur Android 14 ou supérieur, autorisez les notifications si le système le demande. Fictives ne demande pas l’accès au contenu des notifications des autres applications.

### Notes et liens

L’onglet **Notes** propose trois exemples courts : texte seul, lien de démonstration seul, ou texte avec lien. Les exemples utilisent des URL `example.com`.

Le bouton **Partager** ouvre le sélecteur Android. Choisissez vous-même une application destinataire dans ce sélecteur; Fictives n’en choisit aucune et ne s’y intègre pas.

## Installer sur un téléphone avec ADB

### Préparer le téléphone

1. Activez les **options pour les développeurs** puis le **débogage USB** dans Android. Les noms et emplacements des réglages varient selon le fabricant.
2. Connectez le téléphone avec un câble USB de données et déverrouillez son écran.
3. Sur le téléphone, acceptez la demande qui autorise ce PC à utiliser le débogage USB.

La documentation Android décrit [la connexion d’un appareil pour le débogage](https://developer.android.com/studio/run/device).

### Installer l’APK

Depuis la racine du dossier Fictives, activez les outils Android partagés dans cette fenêtre PowerShell. La commande `adb devices` doit afficher le téléphone avec l’état `device`.

```powershell
. ..\.Utilitaires\Activer-Android.ps1
adb devices
adb install .\apk\Fictives-0.2.3-test.apk
```

L’APK de test est aussi disponible dans le [dépôt privé](https://github.com/Thana-Teros/Fictives/blob/v0.2.3/apk/Fictives-0.2.3-test.apk). La commande sans `-r` refuse de remplacer une application déjà installée et préserve ainsi son installation et ses données.

Pour mettre à jour une installation Fictives compatible, utilisez `-r` :

```powershell
adb install -r .\apk\Fictives-0.2.3-test.apk
```

La mise à jour doit avoir le même identifiant de paquet et la même signature. En cas d’erreur de signature, ne désinstallez pas automatiquement l’application existante : sa désinstallation efface ses données. Notez le message avant de décider de la suite.

Si l’identifiant de paquet est déjà pris par une autre signature, le [guide des tests](TESTS.md) explique comment construire une variante avec un identifiant distinct.

Si `adb devices` indique `unauthorized`, déverrouillez le téléphone et acceptez sa demande d’autorisation. Si aucun appareil n’apparaît, vérifiez le câble, le port USB et le débogage. Si plusieurs appareils sont connectés, ajoutez `-s NUMÉRO_DE_SÉRIE` aux commandes ADB.

Après les essais, vous pouvez désactiver le débogage USB dans les options pour les développeurs.

## Premier essai

1. Ouvrez **Notifications** et créez une notification fictive, par exemple **Colis 42**.
2. Touchez la notification affichée par Android pour ouvrir sa fiche de détail.
3. Ouvrez **Notes**, choisissez un exemple, puis touchez **Partager**.
4. Sélectionnez une application destinataire dans le sélecteur Android et vérifiez le contenu transmis.

## Compiler et lancer les tests

Le projet utilise le SDK Android 36 et le JDK 21 partagés dans `.Utilitaires`. Depuis la racine de Fictives, la première commande active ces outils pour la session PowerShell courante. La compilation de vérification écrit son APK dans `build/` pour ne pas remplacer l’APK livré.

```powershell
. ..\.Utilitaires\Activer-Android.ps1
$verificationApk = Join-Path $PWD 'build\Fictives-sdk-check.apk'
.\build.ps1 -OutputApk $verificationApk
.\tests\run.ps1
```

Maven doit être disponible dans `PATH` pour `tests/run.ps1`. `build.ps1` utilise `ANDROID_HOME` et `JAVA_HOME` par défaut; les options `-Sdk` et `-Jdk` restent disponibles.

## Confidentialité et limites

- Les exemples de notes et les notifications sont fictifs et produits localement.
- Les liens sont des URL de démonstration `example.com`.
- Aucun accès réseau, compte, cloud ou télémétrie n’est requis.
- Fictives ne lit pas les notifications des autres applications et ne cible pas d’application destinataire.

## Versions et documentation

- [APK de test 0.2.3](apk/Fictives-0.2.3-test.apk)
- [Historique des versions et empreintes SHA-256](VERSIONS.md)
- [Résultats des tests](TESTS.md)
- [Sources et aperçus de l’icône](assets/launcher/README.md)
- [Flux de versionnement du projet](AGENTS.md)
