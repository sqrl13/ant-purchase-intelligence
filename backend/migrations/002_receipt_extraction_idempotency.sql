create table if not exists receipt_extraction_results(
  user_id uuid not null references app_users(id) on delete cascade,
  idempotency_key char(64) not null,
  source_count smallint not null check(source_count between 1 and 6),
  extraction_version text not null,
  result jsonb not null,
  created_at timestamptz not null default now(),
  expires_at timestamptz not null default now() + interval '30 days',
  primary key(user_id, idempotency_key)
);
create index if not exists receipt_extraction_expiry_idx on receipt_extraction_results(expires_at);

