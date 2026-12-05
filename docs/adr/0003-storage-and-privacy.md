# A local JSONL log, no backup, no network

Status: accepted 2026-12-05.

## Context

The record is sensitive, must survive app updates, must replay deterministically,
and must never leave the device on its own. The app has no server, no account and
no sync. The storage choice decides how much of that is enforceable.

## Decision

### The file

- One file: `filesDir/events.jsonl`, UTF-8, one event per line.
- Every line carries a schema version `v`. A build that meets an unknown version
  refuses to write rather than corrupting the log.
- One writer at a time. Every change rewrites the whole file to a temporary file
  and renames it over the original. Slips are rare; the file stays small.
- Reading tolerates a truncated final line and discards it. Unknown event kinds
  are preserved and ignored, so a newer build's log does not lose data when read
  by an older one.
- Replay sorts by `(localDate, seq)` and is pure. The same file always produces
  the same plant.

### Backup and export

- `android:allowBackup="false"`, `android:fullBackupContent="@xml/backup_rules"`
  and `android:dataExtractionRules="@xml/data_extraction_rules"`, both excluding
  the root and `file` domains. ChatSweep's pair is the verified pattern; a single
  flag is not enough for Android 12+ device-to-device transfer.
- **Export is the only way out.** Settings offers "Export record" through the
  Storage Access Framework (`CreateDocument`, `application/jsonl`). It writes the
  canonical log. It is user-initiated and unencrypted in v1.
- **No import in v1.** Import needs conflict rules and its own ADR.
- Losing the phone loses the record. That is the price of local-only, and the
  export screen says it in one sentence.

### Network and permissions

- No `INTERNET` permission. No analytics, ads, crash reporter or third-party SDK
  that phones home.
- No runtime permissions.
- A Gradle check reads the **merged** manifest and fails the build if `INTERNET`
  appears or if `allowBackup` is not `false`. The README says "no INTERNET, no
  runtime permissions", never "zero permissions".

### Lock and encryption

- No app lock in v1. The log is plaintext in app-private storage; the device lock
  and the app sandbox are the boundary.
- If a lock is added later it is called a **lock**, not encryption. Biometric
  gating does not encrypt the file.
- Encryption, if ever, is its own ADR with key management and recovery rules.

### Deletion

- "Delete everything" rewrites the file empty after a deliberate confirmation.
  It is the single operation that does not append an event. Per-plant deletion is
  deferred.

## Alternatives rejected

- **Room.** Adds KSP, schema export and Android dependencies to a model that is a
  pure function of a small log. ChatSweep's plain-file store with atomic rename
  is the verified house pattern.
- **`SharedPreferences`.** Cannot keep history or a replayable log.
- **Raw SQLite.** More code than the problem needs; the queries are "all events".
- **Cloud sync or backup.** Contradicts local-only, the sensitivity of the
  content, and the no-network promise.
- **Encrypted file in v1.** Key storage, password recovery and migration are a
  product of their own; a half-done version is worse than a clear boundary.

## Consequences

- The export file is the backup. Without a recent export, a lost phone is a lost
  record.
- The log is plaintext to anyone with the unlocked device or root access.
- A corrupted write can lose at most the final line; the rest still replays.
- The file is small enough to rewrite on every event and to export in one go.
- Tests cover round-trip, truncated tail, unknown kinds, atomic replace and the
  manifest gate; none of them need a device.
