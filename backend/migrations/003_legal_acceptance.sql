alter table app_users add column if not exists legal_version text;
alter table app_users add column if not exists legal_accepted_at timestamptz;
