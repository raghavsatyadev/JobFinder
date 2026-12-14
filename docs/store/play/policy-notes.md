# JobFinder Android: Play policy and release notes

Checked 2026-11-27; AI content and local network sections 2026-12-14.

## Generative AI content (answer/13985936, overview answer/14094294)

The phone app runs no AI model, but it does ask the user's own computer to start AI work: ATS
review, tips, translation, resume edits, interview prep and "Shouldn't be in New". So do not rely on
the "merely hosts AI content" exemption. The overview also leaves out "productivity apps that use AI
to improve an existing feature", which fits JobFinder (job tracking). The app has a flag anyway:

- **Report AI content** on a job with AI text (filter reason, ATS review, tips, translation), in the
  resume edits dialog and in the interview prep dialog (`AiContentReport.kt`).
- The user picks a reason and adds a note. The app then opens the email app with the report and the
  start of the AI text, addressed to the developer. The user can edit it; nothing is sent until they
  send it.
- "Shouldn't be in New" is a different thing: it corrects the job filter on the user's own computer
  and reaches nobody else.

Limit: the policy says users report "without needing to exit the app". The report starts in the app
but ends in the email app, because there is no developer server. If Play review rejects this, post
the report from the app to a form or endpoint and update `data-safety.md` and the privacy policy.

## Local network permission declaration (`ACCESS_LOCAL_NETWORK`)

Apps that target API 37+ must declare it in Play Console (App content, permission declaration).
Play allows it only for core functions that the system device picker does not cover.

Paste:

> JobFinder for Android is a companion to the user's own JobFinder desktop app. Its core function is
> to show that computer's jobs over the local network: there is no server and no internet route.
> The permission is used to find the computer (DNS-SD through NsdManager, one JobFinder service
> type), to connect to it over HTTP to sync jobs and receive new-job events, to find it again
> without user action when its IP address changes, and to connect to an address that the user typed
> or scanned from the computer's QR code. The system device picker covers only a device chosen in
> the picker at that moment. It does not cover a typed or scanned address, or the automatic
> reconnect. The app talks only to the paired computer.

If Play rejects it, the fallback is to remove the permission and use the system picker: discovery
already opens it when the permission is missing, but test manual, QR and reconnect paths first.

## Release format

- Upload an Android App Bundle: `scripts/gradle-agent.sh :androidCMP:bundleRelease`, not the APK.
- Enrol in Play App Signing; the release key in the build becomes the upload key.
- `targetSdk` 37 meets Play's target API requirement.

## Build toolchain

The app builds with AGP `9.6.0-alpha03` because compileSdk 37.1 (needed by the Compose 1.13
alphas) is not supported by a stable AGP yet; the newest stable is 9.5.3 (Google Maven, 2026-11-27).
Play does not care which AGP built a bundle, so this does not block publishing. Move to the first
stable 9.6 when it ships.

## New personal developer account: closed test first

Personal Play developer accounts made after 13 Nov 2023 must run a closed test with at least 12
testers who stay opted in for 14 days in a row before production access can be requested. Start it
as early as possible; it is the longest wait in the release.

1. Create the closed-test track, add a Google Group or email list of 12+ testers.
2. Upload the bundle, share the opt-in link, and keep 12+ testers opted in for 14 days.
3. Apply for production access in Play Console (it asks about the test and the testers' feedback).

## Store screenshots

Take them in sample mode so no real jobs show. The release build opens in sample mode only from the
pairing screen of an unpaired phone ("Try with sample jobs").
