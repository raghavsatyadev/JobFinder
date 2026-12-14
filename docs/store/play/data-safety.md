# JobFinder Android: Data safety answers

Play counts data as "collected" when it leaves the phone for the developer or a third party. The
app sends job data only to the user's own computer on the home network (no developer server, no
account), so that traffic is not collection. The one thing that is: Google's code scanner (ML Kit,
`play-services-code-scanner`), used to scan the pairing code, sends diagnostics to Google.
Source: https://developers.google.com/ml-kit/android-data-disclosure (checked 2026-11-27; it lists
data for the latest SDK only, so check again when the library is updated). Checked again 2026-12-14:
the "collected in all features" list still applies; the extra auto-zoom data does not, because the
app does not turn auto zoom on.

**Open:** the hosted privacy policy says the apps send no analytics "to us or anyone else". Change it
to name the code scanner's diagnostics to Google, and to say that the developer receives a report
that the user emails. Play compares the policy with this form.

## Overview questions

- Does your app collect or share any of the required user data types? **Yes** (ML Kit diagnostics).
- Is all of the user data collected by your app encrypted in transit? **Yes** (ML Kit uses HTTPS).
- Do you provide a way for users to request that their data is deleted? **No** (the developer holds
  no user data; ML Kit's diagnostics are held by Google).

## Data types

| Category | Type | Collected | Shared | Processed ephemerally | Required | Purpose |
| --- | --- | --- | --- | --- | --- | --- |
| App info and performance | Diagnostics | Yes | No | No | Required | Analytics |
| App info and performance | Other app performance data | Yes | No | No | Required | Analytics |
| Device or other IDs | Device or other IDs | Yes | No | No | Required | Analytics |

Everything else: **not collected** (location, personal info, financial info, health, messages,
photos and videos, audio, files and docs, calendar, contacts, app activity, web browsing).

Notes:

- Camera frames are not collected: the scanner runs inside Google Play services and returns only
  the scanned text; the app has no camera permission.
- "Required" is the cautious answer: pairing by picking the computer from the list does not use the
  scanner, but users cannot turn ML Kit's diagnostics off.
- Sample mode sends nothing anywhere.

## Permissions (for reference)

`INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_LOCAL_NETWORK` (talk to the user's computer on the
LAN), `POST_NOTIFICATIONS` (new-job alerts). `ACCESS_LOCAL_NETWORK` needs a Play Console
declaration: text in `policy-notes.md`.

## AI content report

**Report AI content** opens the user's email app with a draft. The user sees it and chooses to send
it, so the answers above do not change. Check this again if the app ever sends reports itself.

## Audit false positives

A scanner may report the **Amplitude** and **Firebase Crashlytics** SDKs. Neither is in the app. The
words come from a progress bar's `amplitude` argument (`Progress.kt`) and from sample resume text in
a desktop dev tool (`ResumePdfProbe.kt`). Do not declare them.
