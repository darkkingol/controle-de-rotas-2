-- Migração: campos RodaCoop em public.billing_records.
-- Execute no SQL Editor do Supabase antes de usar o sync do portal RodaCoop.

alter table public.billing_records
  add column if not exists portal_handle bigint,
  add column if not exists situacao text,
  add column if not exists quinzena text,
  add column if not exists operacao text,
  add column if not exists tipo_viagem text,
  add column if not exists apurado_em text;

-- Deduplica handles antigos (mantendo o maior id) e garante upsert idempotente
-- por (user_id, portal_handle). NULLs sao distintos: varias linhas sem handle
-- continuam permitidas. Script idempotente.
delete from public.billing_records a
using public.billing_records b
where a.user_id = b.user_id
  and a.portal_handle is not null
  and a.portal_handle = b.portal_handle
  and a.id < b.id;

create unique index if not exists billing_records_user_handle_uidx
  on public.billing_records (user_id, portal_handle);