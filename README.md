# CallMate AI — Android + AI backend starter

## Included
- Kotlin Android app with Compose dashboard, reports and assistant training UI.
- Android CallScreeningService and role-request flow.
- On-device user blocklist; only explicitly blocked numbers are rejected.
- FastAPI backend with assistant reply and transcript-summary endpoints.
- Demo call reports so the interface can be explored immediately.

## Run Android
1. Install Android Studio and Android SDK 35.
2. Open this folder in Android Studio and sync Gradle.
3. Run the `app` configuration on Android 8.0+.
4. Tap **Enable Android call screening** and approve the Android role.
5. Add a test number to the blocklist and test from another phone.

## Scope and limitations
- Caller ID: this starter receives the incoming number where available; it does not identify every unknown number by name. A caller reputation provider is a separate integration.
- Spam: current implementation blocks numbers explicitly added by the user; reputation-based classification is not connected.
- Reports: currently demo data. Real call-state/call-log synchronization needs further permissions, policy review and device testing.
- SIM AI answering: not implemented as a direct audio bridge. Android's public APIs support screening and call management, but do not provide a general-purpose way for ordinary apps to pipe SIM-call audio into an AI speech pipeline. Use carrier call forwarding to a cloud telephony number and realtime voice agent, or an approved OEM/system integration.

## Production work still required
Authentication, database and encrypted storage; caller reputation integration; real call-log sync;
cloud telephony and realtime speech; consent and AI disclosure; data retention/deletion controls;
rate limiting, monitoring, device testing and Google Play policy review.

Privacy default: do not record or retain audio by default. Keep credentials on the backend, never in the APK.

## Build an installable APK in GitHub Actions (no local Android SDK needed)

1. Create a new GitHub repository and upload the contents of this project ZIP.
2. Open the repository's **Actions** tab and enable workflows if prompted.
3. Select **Build CallMate AI APK** and choose **Run workflow** (or push to `main`).
4. When the run completes successfully, open that run and download the `CallMateAI-debug-apk` artifact.
5. Extract `app-debug.apk`, transfer it to the Realme RMX3951, and install it. If Android asks, allow installation from that file manager/browser.

This creates a debug APK for testing, not a Play Store release. The app is still a starter: AI voice answering is not implemented and requires a cloud telephony/call-forwarding service. Call history currently contains sample data; spam blocking only uses the local blocklist.
