# Icône de lancement Fictives

Le motif ne contient que deux formes: une fiole crème (`#F4E6C8`) et un échantillon carré ambre (`#F0B43C`), sur fond cacao (`#38231E`). Les tracés maîtres sont les SVG de ce dossier. Les PNG sont exportés à partir de ces mêmes tracés.

## Couches

- `Fictives-icon-background.svg` / `.png`: fond opaque uni, 1024 × 1024.
- `Fictives-icon-foreground.svg` / `.png`: fiole et échantillon seuls, fond transparent, 1024 × 1024.
- `Fictives-icon-monochrome.svg` / `.png`: les deux formes en blanc unique, fond transparent, 1024 × 1024.
- `Fictives-icon-color.svg` / `.png`: aperçu couleur complet, 1024 × 1024.

Les ressources de l’APK sont des VectorDrawable dans `res/drawable/` et `res/mipmap-anydpi-v26/`. Leur canevas fait 108 × 108 dp. Le motif est contenu dans x=33–81 dp et y=22–86 dp, donc à l’intérieur de la zone centrale x/y=21–87 dp (66 × 66 dp). Le carré conserve 5 dp d’espace avec le col de la fiole.

## Aperçus

- `Fictives-icon-masks-preview.png`: aperçu sous un masque rond et un carré arrondi.
- `Fictives-icon-48px-preview.png`: quatre rendus réels de 48 × 48 px, couleur et monochrome, chacun sous un masque rond et carré arrondi.

Aucun masque ni cadre n’est intégré au motif adaptatif; Android applique la forme du lanceur.
