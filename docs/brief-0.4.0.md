# unhook 0.4.0 — the exit

Written 2026-12-12 after the second grill round; renumbered to 0.4.0 when the
times moved ahead of it. This is the destructive and external-intent release,
kept apart from `brief-0.2.0.md` on purpose: nothing here shares a tag with the
rename.

## What this release is

1. **About.** One page: export, delete everything, crisis resources, privacy,
   licence, version.
2. **Export.** The log file, byte for byte, to a file the user picks.
3. **Delete everything.** The existing `deleteAll()`, behind a typed confirmation.
4. **Crisis resources.** A static, neutral directory. Ships only once the locale
   is chosen; until then the section is absent, not half-written.
5. **Feedback.** An empty mail draft to the author.

## 1. About and the dead ends

About is reachable from the switcher menu, and from the **read-only notice**, which
today is a dead end: a user whose file was written by a newer build can neither
export nor start over. The read-only page gains exactly one action, "About", and
About offers export and delete-everything there. Recording stays disabled.

The **corrupt notice** also gains "About", with export and delete-everything only.
Export of a broken file is a raw rescue, not a repair; delete-everything is the
repair. Rename, slip and setup stay unavailable in both states.

After delete-everything, the app lands on the empty Setup screen — the same state
as a first run. Confirm this is reachable and does not flash the old record.

## 2. Export

`ACTION_CREATE_DOCUMENT` with a `text/plain` file name, then copy the log's bytes
to the returned `content://` stream. No storage permission on any supported API;
the system picker owns the write. Cancellation is a no-op, not an error.

The copy comes from `EventLogFile.copyTo`, which streams the file as it sits: a v1
file exports as v1, unknown kinds stay verbatim, and a broken file exports broken.
That is the point — it is a rescue, not a validated format.

**Copy** must say, in this order: this is every vessel in one plain file; it is the
record, not a backup; there is no import, so it cannot be restored into the app;
names and dates are readable by anyone who opens it. Never "safe", "backup",
"restore" or "sync".

A destination that fails mid-write surfaces the existing error dialog and leaves
the log untouched; the destination is the user's file, so a partial half is
possible and acceptable.

## 3. Delete everything

`RecordRepository.deleteAll()` writes an empty file without loading, so it works on
a read-only and on a corrupt log. That is the escape hatch; it is also why the
confirmation cannot rely on replay.

Two scopes, two confirmations:

- **The last vessel** (existing, ADR 0012): the habit name is typed, and deleting
  it is the whole record.
- **Delete everything** from About with several vessels: the word `DELETE` is
  typed. The copy names the scope — every vessel, every slip, every name — and
  says it is permanent and cannot be restored from an export.

After either, the empty state, not a blank Home.

## 4. Crisis resources

A static list: names, numbers, hours, and one line saying the services are
external and unaffiliated. Opened with `ACTION_VIEW` on `https:` or `tel:`; no
`INTERNET` permission is needed, and the browser or dialer does the work.

Every launch is wrapped in `try/catch (ActivityNotFoundException)` with a short
notice if nothing handles it. No `resolveActivity` preflight, so no `<queries>`
entry and no API 30+ package-visibility trap.

May: names, numbers, hours, "external", "unaffiliated", the locale.
May not: "reach out", "you are not alone", "if you feel", "free" or
"confidential" as a third-party claim, any efficacy claim, any endorsement, any
screening.

Ships only when the locale is decided. Conditional rendering is fine; a placeholder
translated badly is not.

## 5. Feedback

One row: "Feedback". It launches `mailto:` to the author with no subject, no body,
no version and no vessel data — an empty draft the user writes from scratch.

If no mail app exists, the row does not crash: it shows a short notice with the
address, selectable so it can be copied. No address on the page until the tap, as
decided; it is still readable by anyone who unpacks the APK, which is accepted.

The privacy block must admit the one thing that leaves: the mail app sends what the
user types. Nothing else leaves the app.

## Tests

- Export: the written bytes equal the log's bytes for a v2 file, a v1 file, a file
  with an unknown kind, and a corrupt file; a cancelled picker writes nothing; a
  failing stream leaves the log untouched.
- Delete: `deleteAll` empties a read-only file and a corrupt file; the app lands on
  Setup; the typed word is required and case-sensitive.
- Intents: a missing mail app and a missing browser are handled without a crash.
  The gate cannot see this, so the device matrix carries it.
- Notices: About is reachable from read-only and corrupt; recording stays disabled.

## Verification

`./gradlew check assembleDebug`. Device work is the bulk of this release: API 26,
30 and 36; no mail app; no browser; the system file picker cancelled and completed;
a read-only file; a corrupt file; delete-everything from both.

## Release

`0.4.0`, versionCode 4, one tag. Notes spell out what is exported, that there is no
import, and that deleting is permanent. A developer-signed APK and an F-Droid build
with the same versionCode cannot update each other; say so where the downloads are
listed.
