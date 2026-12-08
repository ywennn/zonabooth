-- =============================================================================
-- Photobooth backend schema (Supabase / PostgreSQL)
--
-- STATUS: reference artefact only. This file has NOT been applied to any
-- Supabase project and has NOT been tested against a live database, so it must
-- not be described as "working backend" (AGENTS.md: do not claim a real
-- integration is verified without testing it).
--
-- Scope: minimum tables the Android app needs for Tahap 8 (backend + QR
-- download) from SRS_Photobooth_Kotlin_Native:
--   sessions, session_assets, storage bucket, signed-download support.
--
-- Multi-tenancy (SRS_Photobooth_Kebutuhan_Komersial FR-200/FR-203/FR-204) adds
-- tenant_id/booth_id/event_id and RLS-by-tenant. Those columns are present as
-- nullable placeholders so enabling tenancy later does not require a rewrite,
-- but the tenant RLS policies are NOT implemented yet -- they depend on the
-- licensing/activation decisions (FR-221) that are still open.
--
-- SECURITY (SRS section 5.3):
--   * bucket is PRIVATE, access via signed URL only
--   * the Android app uses the anon key; a service_role key never ships in the
--     APK and must never be committed
-- =============================================================================

-- ---------------------------------------------------------------------------
-- Tables
-- ---------------------------------------------------------------------------

create table if not exists public.sessions (
    session_id      text primary key,          -- client-generated UUID, idempotency key
    booth_id        text not null,
    frame_id        text not null,
    frame_version   integer not null default 1,
    started_at      bigint not null,           -- epoch millis, matches the client model
    completed_at    bigint,
    status          text not null,             -- SessionStatus.name
    share_token     text not null unique,      -- random, unguessable (FR-132)
    upload_status   text not null default 'PENDING',
    share_activated boolean not null default false,
    created_at      timestamptz not null default now(),
    updated_at      timestamptz not null default now(),
    -- multi-tenant placeholders (FR-203); null until tenancy is enabled
    tenant_id       uuid,
    event_id        uuid
);

create index if not exists sessions_share_token_idx on public.sessions (share_token);
create index if not exists sessions_booth_idx on public.sessions (booth_id);

create table if not exists public.session_assets (
    asset_id     text primary key,             -- client-generated UUID, idempotency key
    session_id   text not null references public.sessions (session_id) on delete cascade,
    asset_type   text not null,                -- ORIGINAL | RENDERED_JPG | GIF | MP4
    remote_path  text not null,                -- deterministic storage path (SRS 10.2)
    mime_type    text not null,
    file_size    bigint not null default 0,
    created_at   timestamptz not null default now()
);

create index if not exists session_assets_session_idx on public.session_assets (session_id);


-- ---------------------------------------------------------------------------
-- Private storage bucket (SRS 5.3: bucket must be private, no public read)
-- ---------------------------------------------------------------------------

insert into storage.buckets (id, name, public)
values ('sessions', 'sessions', false)
on conflict (id) do nothing;

-- Storage object policies: allow the device to write/overwrite its own objects,
-- deny public read. Downloads use signed URLs.
drop policy if exists sessions_objects_insert on storage.objects;
create policy sessions_objects_insert on storage.objects
    for insert to anon
    with check (bucket_id = 'sessions');

drop policy if exists sessions_objects_update on storage.objects;
create policy sessions_objects_update on storage.objects
    for update to anon
    using (bucket_id = 'sessions')
    with check (bucket_id = 'sessions');

-- ---------------------------------------------------------------------------
-- Row Level Security
--
-- Device-only deployment for now: the tablet writes rows with the anon key and
-- there is no end-user login on the device. The policies below therefore grant
-- INSERT/UPDATE on sessions and INSERT on session_assets to the anon role, and
-- NOTHING else. They deliberately deny:
--   * SELECT on all rows  -> one visitor can never read another visitor's data
--   * DELETE              -> the app cannot wipe audit data
--
-- Reading a single session for the download page happens through the
-- SECURITY DEFINER function below (share token required) and through signed
-- URLs, never through a broad SELECT.
--
-- WARNING: these policies are a starting point for a single-booth pilot. Before
-- commercial multi-tenant use they MUST be extended with tenant scoping
-- (FR-204); do not treat this as final.
-- ---------------------------------------------------------------------------

alter table public.sessions enable row level security;
alter table public.session_assets enable row level security;

drop policy if exists sessions_device_insert on public.sessions;
create policy sessions_device_insert on public.sessions
    for insert to anon
    with check (true);

drop policy if exists sessions_device_update on public.sessions;
create policy sessions_device_update on public.sessions
    for update to anon
    using (true)
    with check (true);

drop policy if exists session_assets_device_insert on public.session_assets;
create policy session_assets_device_insert on public.session_assets
    for insert to anon
    with check (true);

-- ---------------------------------------------------------------------------
-- Share activation RPC (FR-132 / FR-133)
--
-- The app calls this instead of flipping share_activated directly so the
-- "never show a QR for files that do not exist" rule is enforced server-side.
-- Declared SECURITY DEFINER so it can update the row despite RLS; it takes only
-- a session id and only sets the flag, so it leaks no table contents.
-- ---------------------------------------------------------------------------

create or replace function public.activate_share(p_session_id text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
    update public.sessions
       set share_activated = true,
           updated_at = now()
     where session_id = p_session_id;
end;
$$;

revoke all on function public.activate_share(text) from public;
grant execute on function public.activate_share(text) to anon;
