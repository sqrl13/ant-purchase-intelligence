create extension if not exists pgcrypto;
create table if not exists app_users(id uuid primary key default gen_random_uuid(), email text unique not null, password_hash text not null, created_at timestamptz not null default now(), deleted_at timestamptz);
create table if not exists refresh_tokens(id uuid primary key default gen_random_uuid(), user_id uuid not null references app_users(id) on delete cascade, token_hash text unique not null, expires_at timestamptz not null, revoked_at timestamptz, created_at timestamptz not null default now());
create index if not exists refresh_tokens_user_idx on refresh_tokens(user_id);
create table if not exists sync_snapshots(user_id uuid primary key references app_users(id) on delete cascade, revision bigint not null, device_id uuid not null, ciphertext bytea not null, nonce bytea not null, auth_tag bytea not null, updated_at timestamptz not null default now());
create table if not exists telemetry_events(id uuid primary key, user_id uuid references app_users(id) on delete cascade, event_type text not null check(event_type in ('metric','crash')), name text not null, occurred_at timestamptz not null, attributes jsonb not null default '{}', created_at timestamptz not null default now());
create index if not exists telemetry_time_idx on telemetry_events(occurred_at);
create table if not exists deletion_requests(id uuid primary key default gen_random_uuid(), user_id uuid not null references app_users(id) on delete cascade, requested_at timestamptz not null default now(), completed_at timestamptz);
