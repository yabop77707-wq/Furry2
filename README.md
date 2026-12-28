# Furry Rampage

An original, stylized 3D Android city-smash prototype. It takes inspiration from the broad idea of a giant playful creature rampaging through a toy-like city, while using original code and procedural graphics.

## Play
- Hold and drag anywhere to move the creature.
- Release to smash the nearest building when close enough.
- Landscape orientation; Android 6.0+ (OpenGL ES 2.0).

## Build an APK without a local development setup
1. Open the **Actions** tab in this repository.
2. Select **Build Android APK**.
3. Press **Run workflow** (or wait for a build after a push to `main`).
4. Open the completed workflow run and download the `FurryRampage-Android-APK` artifact.
5. Extract the ZIP and install `app-debug.apk` on your Android phone. Allow installation from your browser/files app if Android asks.

The APK is currently a debug build for testing. It is not a signed Play Store release.

## Current prototype
- OpenGL ES 2.0 3D scene, perspective camera and touch movement.
- Procedurally generated rounded creature and colorful city blocks.
- Tap-to-smash building interaction with two-hit durability.
- Score counter (+100 per destroyed building).
- Procedural debris bursts after a building is destroyed.
- Extra rounded fur tufts on the original creature.
- Automated APK build on GitHub Actions.

## Build status

The repository contains an early playable prototype, not a finished Pawperty Damage equivalent. The latest source changes have been committed; an APK build has not yet been verified. The GitHub Actions workflow is configured to build on pushes to `main` and can also be started manually from the Actions tab.

## Next development milestones
- Better creature fur, facial animation and custom original 3D models.
- Destruction debris, particles, sound and score.
- Mobile performance settings, menus and save data.
