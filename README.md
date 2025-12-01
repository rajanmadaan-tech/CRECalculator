CRE Calculator Android project - Debug APK ready via GitHub Actions
==================================================================

I prepared this project to build a ready-to-install DEBUG APK automatically using GitHub Actions (no Android Studio needed).

What I changed:
- App name: The New Haus CRE Calculator
- Blue color theme
- Workflow action builds the DEBUG APK (assembleDebug) and uploads it as artifact.

How to get the APK (no Android Studio):
1. Create a GitHub repository and push the project files in this ZIP to the repo root.
2. On GitHub, go to Actions. The workflow "Android Build" should run automatically on push.
3. After the workflow finishes, download the artifact named 'CRECalculator-apk' which will include the debug APK (installable on your Android phone).

If you'd like, I can:
- Add signing (for Play Store) — requires generating a keystore (I can guide or produce one).
- Change colors/icons or add a logo (upload your logo and I'll include).
- Build and host the APK for you using a build service (requires consent).
