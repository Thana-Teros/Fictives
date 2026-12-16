# Tests et livraison

## 0.1.0

- Compilation de l’APK Android: réussie avec powershell -ExecutionPolicy Bypass -File .\\build.ps1; signature de test vérifiée par apksigner.
- Tests Robolectric repris du module source: 3 réussis (ouverture de la fiche depuis une notification, remplacement même ID et canal silencieux, groupe mixte).
- ADB du SDK disponible; aucun appareil connecte (adb devices -l vide), aucune installation tentee.
- Vérification sur appareil de l’affichage réel des scénarios: reste à faire.
- Partage Android: hors périmètre de la 0.1.0, à tester en 0.2.0.

