# ANT — final video runbook

The Build Week video must prove the submitted product works. Record the current Android APK, not an old mock-up, pre-rendered product screen or a third-party receipt. Keep the final public YouTube upload under three minutes and include English audio.

## Do not use the archived render

`output/` is intentionally ignored by Git. The older MP4 files there predate the final brand-safe app flow and may show obsolete navigation or third-party merchant names. They are reference material only and must not be submitted.

## Exact judge route to record

1. Start from a clean install of `ANT-hackathon-demo.apk`.
2. Complete or skip onboarding.
3. Open **Scan**, choose **Use prepared demo receipt**, then choose **Process receipt**.
4. On **Review receipt**, show the highlighted uncertain sparkling-cola item and correct it before confirming.
5. Confirm the receipt, open **See evidence**, and show the period, receipts used, calculation and limitation.
6. Return home, open a likely-needed prediction and add it to the shopping list.
7. End on the privacy/local-first or evidence screen, not on a health diagnosis claim.

This is the same sequence covered by `CriticalPathTest`.

## Capture options

### Android Studio emulator

1. Build the current APK:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\package-hackathon-apk.ps1
```

2. In Android Studio, launch an emulator and install `artifacts/hackathon/ANT-hackathon-demo.apk`.
3. Use **Device Explorer** or `adb` screen recording. Make sure the status bar does not reveal personal account information.
4. Record each route step slowly enough for a judge to read the evidence. Trim mistakes, not substantive product behaviour.

### Physical Android device

1. Install the packaged APK.
2. Enable the device's built-in screen recorder, with microphone audio if you narrate live.
3. Use the prepared synthetic receipt only. Do not expose real receipts, notifications, names, email addresses or device identifiers.

## English narration guide

Use your own natural voice if possible. The narration should make one promise only: ANT helps people notice what their purchases reveal, and then shows the evidence so they can decide what to do.

Suggested opening:

> Small purchases are easy to forget — a coffee between meetings, a Friday snack, one more item in the basket. ANT turns the receipts people already have into patterns they can verify, without judging them or pretending to know what they consumed.

Suggested evidence moment:

> ANT does not ask you to trust a black box. This result shows the period, the receipts used, the comparison and its limitation. It knows what was purchased, not who consumed it.

Suggested close:

> ANT makes the next choice more intentional by making the last one understandable.

## Final review before upload

- [ ] Duration is below three minutes.
- [ ] English audio is present and the speech is intelligible.
- [ ] The footage shows the current functional APK and the exact version linked for testing.
- [ ] There are no real merchant logos, personal receipts, secrets, notification banners, account names or third-party copyrighted material.
- [ ] Every claim visible in the video is purchase-based, evidence-backed and non-medical.
- [ ] The YouTube upload is public and its final URL is copied into Devpost.
