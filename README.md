# Pixel Adventure

Jeu de plateforme rétro natif pour Android, inspiré des jeux de plateforme classiques. Le héros, les décors et les ennemis sont dessinés directement avec Android Canvas : aucune image ni aucun asset externe n’est requis.

## Fonctionnalités

- 20 niveaux avec difficulté progressive.
- Une seule vie par tentative : toute mort ramène automatiquement au niveau 1 et réinitialise le score de la tentative.
- Déplacement, saut variable, temps de coyote et tampon de saut pour des contrôles tactiles réactifs.
- Pièces, blocs bonus, briques, pics, trous et deux types d’ennemis.
- Ennemis classiques à écraser et ennemis à piquants à éviter.
- Mode paysage, plein écran, pause et contrôles multi-touch.
- Menu, HUD, écran de niveau terminé et écran de victoire.

## Contrôles

- Bouton **<** : aller à gauche.
- Bouton **>** : aller à droite.
- Bouton **SAUT** : sauter ; maintenir le bouton pour un saut plus haut.
- Bouton **II** : mettre en pause.
- Toucher l’écran pour commencer, reprendre ou rejouer.

Atteignez le drapeau pour terminer un niveau. Terminez les 20 niveaux sans mourir pour gagner. Les ennemis à piquants ne peuvent pas être écrasés.

## Télécharger l’APK depuis GitHub

1. Ouvrez l’onglet **Actions** du dépôt et sélectionnez le workflow **Android APK** correspondant à cette branche ou à la PR.
2. Attendez que l’exécution soit verte, puis téléchargez l’artefact **pixel-adventure-debug-apk** en bas de la page de la run.
3. Décompressez le ZIP téléchargé et installez le fichier `app-debug.apk` sur un appareil Android 6.0 ou supérieur.

L’artefact est conservé pendant 30 jours. Sur une tablette, utilisez le site GitHub dans le navigateur si le bouton de téléchargement n’apparaît pas dans l’application.

## Compiler l’APK

Prérequis : JDK 17 et Android SDK Platform 34.

```bash
./gradlew assembleDebug
```

L’APK est généré dans `app/build/outputs/apk/debug/app-debug.apk` et peut être installé sur un smartphone Android 6.0 ou supérieur.

## Tests

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
```

Les tests couvrent la validation des 20 niveaux, les déplacements, les sauts, les pièces, la pause, les ennemis, les chutes, la progression et la réinitialisation après une mort.

## Structure

- `app/src/main/java/com/retro/platformer/game/GameEngine.java` : physique et règles du jeu, sans dépendance Android.
- `app/src/main/java/com/retro/platformer/game/Levels.java` : définition des 20 niveaux.
- `app/src/main/java/com/retro/platformer/game/Level.java` : tuiles et parsing des tableaux.
- `app/src/main/java/com/retro/platformer/GameView.java` : rendu pixelisé, caméra et contrôles tactiles.
- `app/src/main/java/com/retro/platformer/MainActivity.java` : activité plein écran en mode paysage.
- `app/src/test/java/com/retro/platformer/game/` : tests unitaires JVM.

Pour modifier les niveaux, ajustez les constructeurs `level01()` à `level20()` dans `Levels.java`. Les symboles de tuiles sont définis dans `Level.java`.
