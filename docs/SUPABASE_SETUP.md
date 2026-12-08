# Supabase Setup

How to connect the booth to Supabase, and where the keys go.

> **Status:** the Android adapter is implemented and compiles, but it has **not**
> been run against a live Supabase project yet. Per `AGENTS.md`, nothing here is
> claimed as verified until it is tested against real infrastructure.

## 1. Where the keys go

Put them in `local.properties` in the project root. That file is **gitignored**
(`.gitignore:7`), so nothing is ever committed.

```properties
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_ANON_KEY=<anon public key>
```

Rules:
- No quotes, no spaces around `=`.
- Values are read by `androidApp/build.gradle.kts` and injected as
  `BuildConfig.SUPABASE_URL` / `BuildConfig.SUPABASE_ANON_KEY`.
- **Never** put a `service_role` key here or anywhere in this repo. It must only
  ever live server-side (SRS §5.3).

Get both values from Supabase Dashboard → **Project Settings → API**:
- `Project URL` → `SUPABASE_URL`
- `Project API keys` → `anon` / `public` → `SUPABASE_ANON_KEY`

## 2. What happens when the keys are missing

Nothing breaks. The app builds and runs fully offline:

- `BuildConfig.SUPABASE_URL` and `SUPABASE_ANON_KEY` are empty strings.
- `SupabaseRemoteSyncDataSource.isConfigured` is `false`.
- Any call returns a failure `Result` with a clear message instead of crashing.
- The local outbox keeps the jobs as `PENDING`, so nothing is lost — the upload
  simply resumes once the keys are provided and the app is rebuilt.

This is intentional: SRS requires the booth to keep working with no internet.

## 3. Apply the schema

`supabase/schema.sql` is a **reference artefact**. It has not been applied or
tested. To use it:

1. Open Supabase Dashboard → **SQL Editor**.
2. Paste the contents of `supabase/schema.sql`.
3. Review section by section before running — especially the RLS policies. They
   currently allow the device (anon role) to insert/update sessions and insert
   assets, and deny all reads and deletes.
4. Run it.

Read the warnings inside the file first. In particular:

- The bucket must stay **private** (SRS §5.3).
- Tenant-scoped RLS (FR-204) is **not** implemented; tenancy decisions are still
  open. Do not treat these policies as production-ready for multi-tenant use.

## 4. How the app uses the API

| Operation | Endpoint |
|---|---|
| Upsert session metadata | `POST /rest/v1/sessions` with `Prefer: resolution=merge-duplicates` |
| Upload an asset | `POST /storage/v1/object/sessions/<path>` with `x-upsert: true` |
| Activate share token | `POST /rest/v1/rpc/activate_share` |

Idempotency (SRS §10.2): `session_id` and `asset_id` are client-generated UUIDs
and the storage path is derived from them, so a retried upload overwrites
instead of duplicating.

## 5. Verifying it actually works

Not done yet. When you have keys, the check is:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:GRADLE_USER_HOME='D:\gradle-build-home'
.\gradlew.bat :androidApp:assembleDebug --console=plain --max-workers=1
```

Then, on a device with a session that has a rendered JPG, trigger the upload
worker and confirm in the Supabase dashboard:

1. A row appears in `sessions`.
2. The JPG appears in Storage under `sessions/<session_id>/rendered_jpg/<asset_id>.jpg`.
3. Re-running the worker does **not** create a second row or a second object.

Until that is observed on real infrastructure, the backend integration stays
"implemented, unverified".
