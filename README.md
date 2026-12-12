# HOKBENTOTO PHISHING DETECTOR — Android V2.1 source

## Build with GitHub Actions
1. Upload the contents of this folder to the root of the GitHub repository, replacing the old files.
2. Open **Actions** → **Build Android APK** → **Run workflow**.
3. Download the `PHISHING_DETECTOR_APK_V2` artifact after the workflow succeeds.
4. Extract the artifact ZIP and install `app-debug.apk`.

## Updates in V2.1
- Replaced launcher icon assets with a black-and-gold HOKBENTOTO wordmark and crown.
- Added a round launcher icon.
- Increased versionCode to 3 and versionName to 2.1 so Android can recognize it as a newer build.
- Added the INTERNET permission. This is a normal permission and does not trigger an Android runtime permission dialog.
- Does not request camera, location, contacts, microphone, or storage permissions.

## Important limitation
This is still a native UI prototype. The START button does not perform a real Google search or phishing scan. A live scanner needs a configured backend, an authorized search API, and a verified official-domain allowlist. The app does not submit credentials or forms.

## If the app still closes
The source ZIP alone cannot confirm a successful build or diagnose a device-specific crash. Run the GitHub Actions build, install the new APK, and if it still closes, provide the crash log from Android or GitHub build output.
