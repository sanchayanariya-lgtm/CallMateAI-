# Realme device setup and test plan

## 1. Install and grant the screening role
1. Install the debug APK built from this Android Studio project.
2. Open CallMate AI and tap **Enable Android call screening**.
3. Approve the Android system prompt. If the prompt was dismissed, look in
   Settings > Apps > Default apps > Caller ID & spam app (wording varies by Realme UI build)
   and select CallMate AI if it appears.
4. Keep the normal Phone app as the default dialer unless a later build explicitly requires
   a dialer-role migration.

Android invokes the selected screening service before an incoming call is shown. The service
must respond within five seconds. The current app does a local blocklist check only.

## 2. Realme background/battery settings
Realme menu names differ by model and Realme UI version. Use the closest available path:

- Realme UI 7.0 / 6.0: Settings > Battery > Power saving settings > App battery management
  > CallMate AI > allow background activity.
- Realme UI 5.0 / 4.0 / 3.0: Settings > Battery > Advanced / More settings
  > Optimized battery use. Find CallMate AI and select the least restrictive available option.
- If your phone exposes Auto launch / App launch management, allow CallMate AI to launch
  automatically.
- If available, lock CallMate AI in the Recent Apps screen.
- Do not enable aggressive power saving while testing.

These options help background reliability; Android Telecom should still bind the screening
service for incoming calls. They do not grant call-audio access.

## 3. Safe test procedure
Use a second phone and two test numbers you control.

A. Allow test
- Ensure test number is not on the blocklist.
- Call the Realme phone.
- Expected: the call rings normally.

B. Block test
- Add the second phone's number to CallMate AI blocklist.
- Call again.
- Expected: the call is rejected by screening and appears in the system blocked-call history
  where supported by the dialer.

C. Unblock test
- Remove the number and call again.
- Expected: normal ringing resumes.

D. Reboot test
- Restart the Realme phone, wait for mobile service, and repeat A/B.
- Expected: screening role and blocklist persist.

E. Battery test
- Repeat after enabling background activity and after a normal overnight idle period.
- Record whether screening still works.

## 4. Troubleshooting
- If calls do not screen, confirm CallMate AI still holds the Android call-screening role.
- Confirm the number is entered in international or local format; current code compares the
  last 10 digits.
- Check that the number is not hidden/private. Android may not provide a usable number for
  restricted caller IDs.
- Recheck the Realme battery/app-launch restrictions.
- Some OEM dialers, carrier configurations and dual-SIM combinations behave differently;
  record exact Realme model, Android version, Realme UI version and SIM slot/provider.

## 5. Known MVP limits
- Only manually blocked numbers are blocked. Automatic spam reputation is not integrated.
- Caller name lookup is not integrated.
- Call reports shown in the app are demo records, not yet synced from the phone call log.
- AI auto-answer is a settings placeholder. Direct two-way audio for normal SIM calls is not
  exposed as a general third-party Android API. A carrier call-forwarding/cloud telephony
  voice bridge is required for a supported live AI receptionist.
- Do not record or retain calls without suitable notice, consent and privacy controls.

## Official references
- Android CallScreeningService API: https://developer.android.com/reference/android/telecom/CallScreeningService
- Realme optimized battery-use guidance:
  https://www.realme.com/in/support/kw/doc/2068398


## 6. CallMate AI Realme-specific diagnostic build
The app home screen now displays manufacturer/model, Android release, API level, build display,
and whether CallMate AI currently holds the Android call-screening role. It also provides shortcuts
to Android's Default apps settings and CallMate AI's App info page. Re-open the Home tab after
returning from Settings to refresh the role status.

The screening service now explicitly passes through non-incoming calls on Android 10+ and only
checks the local user blocklist for incoming calls.
