# A local JSONL log, no backup, no network

Status: accepted 2026-12-05. The storage and privacy rules still apply; the
event kinds and rank rules are in ADR 0005.

## Context

The record is sensitive, must survive app updates, must replay deterministically,
and must never leave the device on its own. The app has no server, no account and
no sync. The storage choice decides how much of that is enforceable.

## Decision

### The file

- One file: `filesDir/events.jsonl`, UTF-8, one event per line.
- Every line carries a schema version `v`. If any line has a `v` higher than the
  build understands, load read-only, refuse every append, and say "update the
  app". Never replay the lines you understand and show a partial vessel.
- A new event kind that changes state bumps `v`. An unknown kind at the current
  `v` must be annotation-only, or an older build would silently ignore a slip
  that empties a tank.
- One writer at a time. Every change rewrites the whole file to a temp file in
  the same directory, flushes it, calls `FileChannel.force(true)`, then
  `Files.move(tmp, target, ATOMIC_MOVE, REPLACE_EXISTING)`. The rename is the
  durability boundary; there is no directory fsync in v1. If the filesystem
  cannot do an atomic move, fail clearly; never fall back to a copy that truncates
  the target. Delete the temp on failure.
- Reading tolerates a truncated final line and discards it. A malformed middle
  line fails closed with its line number. The next whole-file write repairs the
  tail.
- Unknown kinds at the current version are preserved verbatim and ignored by
  replay, so a newer build's log is not lost when read by an older one.
- Replay sorts by `(localDate, seq)` and is pure. The same file always produces
  the same vessel.

### Codec and dates

- `kotlinx-serialization-json` with `ignoreUnknownKeys = true` and
  `encodeDefaults = true`; one `decodeFromString` per line.
- Decode the envelope first (`v`, `id`, `kind`, `vesselId`, `localDate`, `seq`,
  `ts`) and then `data` by kind. No polymorphic sealed classes: an unknown
  subtype throws and breaks forward compatibility.
- JSON escapes newlines, so tank names cannot break framing. Strip a UTF-8 BOM,
  skip blank lines, accept CRLF.
- Unknown fields on a known kind are dropped on rewrite. Adding a field is a
  version bump, not an exception.
- `java.time.LocalDate` (API 26) with an ISO `yyyy-MM-dd` serializer that rejects
  date-times. No `kotlinx-datetime`. `today` is injected at the UI edge; no
  `now()` or `systemDefault()` in `record/` or `vessel/`.

### Backup and export

- `android:allowBackup="false"`, `android:fullBackupContent="@xml/backup_rules"`
  and `android:dataExtractionRules="@xml/data_extraction_rules"`, both excluding
  the root and `file` domains. ChatSweep's pair is the verified pattern; a single
  flag is not enough for Android 12+ device-to-device transfer.
- **Export is the only way out.** Settings offers "Export record" through the
  Storage Access Framework (`CreateDocument`, `application/jsonl`). It writes the
  canonical log. It is user-initiated and unencrypted in v1.
- **Export is not a backup in v1.** There is no import, so the file cannot restore
  the record. The UI says so in one sentence. A lost phone still loses the
  record.
- **No import in v1.** Import needs conflict rules and its own ADR.
- Losing the phone loses the record. That is the price of local-only, and the
  export screen says it in one sentence.

### Network and permissions

- No `INTERNET` permission. No analytics, ads, crash reporter or third-party SDK
  that phones home.
- No runtime permissions.
- A Gradle check reads the **merged** manifest through AGP's
  `SingleArtifact.MERGED_MANIFEST`. It fails if `INTERNET` appears in
  `uses-permission` or `uses-permission-sdk-23`, or if `application@allowBackup`
  is absent or not `"false"`. It also checks that `backup_rules.xml` and
  `data_extraction_rules.xml` are present and exclude the root and `file`
  domains.
- Wire the gate to `check` and `assemble` per variant, never `preBuild` (cycle
  through `processManifest`). Unit-test the pure checker with five XML fixtures:
  clean, `INTERNET`, `INTERNET` in `uses-permission-sdk-23`, missing
  `allowBackup`, `allowBackup="true"`.
- Android's `gradle-recipes` shows the task shape, but that repository carries no
  licence metadata on GitHub. Use the API idea and write the task; do not copy
  code.
- The README says "no INTERNET, no runtime permissions", never "zero
  permissions".

### Lock and encryption

- No app lock in v1. The log is plaintext in app-private storage; the device lock
  and the app sandbox are the boundary.
- If a lock is added later it is called a **lock**, not encryption. Biometric
  gating does not encrypt the file.
- Encryption, if ever, is its own ADR with key management and recovery rules.

### Deletion

- "Delete everything" rewrites the file empty after a deliberate confirmation.
- Per-vessel delete rewrites the file without that vessel. Deleting the last
  vessel is delete-everything with a typed confirmation. ADR 0012 covers both.
- These two are the only operations that do not append an event; the log is
  otherwise append-only.
- Delete-everything must work even when the file is read-only from a future `v`,
  or the app is bricked. A future file cannot lose one vessel.

## Alternatives rejected

- **Room.** Adds KSP, schema export and Android dependencies to a model that is a
  pure function of a small log. The temp-file-plus-atomic-move pattern is right;
  ChatSweep's `DecisionStore` also has a non-atomic copy fallback that must not be
  copied.
- **Okio.** At minSdk 26 it wraps the `java.nio` call we can write, and it does
  not fsync.
- **`kotlinx-datetime`.** `java.time` is available at API 26; no dependency and
  no desugaring.
- **`SharedPreferences`.** Cannot keep history or a replayable log.
- **Raw SQLite.** More code than the problem needs; the queries are "all events".
- **Cloud sync or backup.** Contradicts local-only, the sensitivity of the
  content, and the no-network promise.
- **Encrypted file in v1.** Key storage, password recovery and migration are a
  product of their own; a half-done version is worse than a clear boundary.

## Consequences

- The export file is the only copy off-device. Without import it is not a restore
  path.
- The log is plaintext to anyone with the unlocked device or root access.
- A lost or truncated write leaves the previous file intact; a truncated tail is
  discarded and repaired on the next save.
- An unknown schema version freezes writes instead of risking a partial vessel.
- The file is small enough to rewrite on every event and to export in one go; one
  `force` per save is acceptable because slips are rare.
- The full test list is in [`docs/testing.md`](../testing.md); none of it needs a
  device.
