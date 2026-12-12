-- 0001_listings.sql
-- Real-estate listings for منصة عقارات العراق (Dec 12 2026).
-- Adds the property domain the العقارات tab reads. The jobs tables stay
-- untouched and dormant; nothing here touches them.
--
-- APPLIED on Dec 12 2026 in the project's SQL editor (ref fkcskatjsufgsdweznna),
-- statement by statement because the editor's CodeMirror mangled a single large
-- paste. Verified afterwards by query: 19 columns, 4 policies on listings, RLS
-- enabled, 2 triggers, the listing-media bucket, and 3 storage policies.

create table if not exists public.listings (
  id             uuid primary key default gen_random_uuid(),
  owner_id       uuid not null references auth.users (id) on delete cascade,
  purpose        text not null check (purpose in ('sale', 'rent')),
  property_type  text not null check (property_type in ('apartment', 'house', 'land', 'shop', 'office')),
  title          text not null check (char_length(title) between 3 and 80),
  description    text,
  price          bigint not null check (price >= 0),
  currency       text not null default 'IQD',
  area_sqm       integer check (area_sqm is null or area_sqm > 0),
  rooms          smallint check (rooms is null or rooms between 0 and 30),
  baths          smallint check (baths is null or baths between 0 and 20),
  floor          smallint,
  furnished      boolean not null default false,
  country_code   text not null default 'IQ',
  governorate_id integer references public.governorates (id),
  area_id        integer references public.areas (id),
  district_text  text,                      -- optional finer detail the user types
  media          jsonb not null default '[]'::jsonb,  -- [{url, kind}] like the Aqar model
  status         text not null default 'active' check (status in ('active', 'sold', 'rented', 'hidden')),
  is_paid        boolean not null default false,
  paid_until     timestamptz,
  created_at     timestamptz not null default now(),
  updated_at     timestamptz not null default now()
);

create index if not exists listings_feed_idx on public.listings (status, created_at desc);
create index if not exists listings_place_idx on public.listings (governorate_id, area_id);
create index if not exists listings_owner_idx on public.listings (owner_id);
create index if not exists listings_paid_idx on public.listings (is_paid, paid_until);

alter table public.listings enable row level security;

-- Anyone, signed in or not, sees active listings.
drop policy if exists listings_read_active on public.listings;
create policy listings_read_active on public.listings
  for select using (status = 'active' or owner_id = auth.uid());

-- Owners write their own rows.
drop policy if exists listings_insert_own on public.listings;
create policy listings_insert_own on public.listings
  for insert with check (owner_id = auth.uid());

drop policy if exists listings_update_own on public.listings;
create policy listings_update_own on public.listings
  for update using (owner_id = auth.uid()) with check (owner_id = auth.uid());

drop policy if exists listings_delete_own on public.listings;
create policy listings_delete_own on public.listings
  for delete using (owner_id = auth.uid());

-- The paid flag is admin-controlled: an owner cannot promote their own listing.
create or replace function public.listings_guard_paid() returns trigger
language plpgsql security definer set search_path = public as $$
declare is_admin boolean;
begin
  select (role = 'admin') into is_admin from public.profiles where id = auth.uid();
  if coalesce(is_admin, false) then return new; end if;
  if tg_op = 'UPDATE' then
    new.is_paid := old.is_paid;
    new.paid_until := old.paid_until;
  else
    new.is_paid := false;
    new.paid_until := null;
  end if;
  return new;
end $$;

drop trigger if exists listings_guard_paid_trg on public.listings;
create trigger listings_guard_paid_trg
  before insert or update on public.listings
  for each row execute function public.listings_guard_paid();

-- updated_at
create or replace function public.listings_touch_updated_at() returns trigger
language plpgsql as $$ begin new.updated_at := now(); return new; end $$;

drop trigger if exists listings_touch_trg on public.listings;
create trigger listings_touch_trg
  before update on public.listings
  for each row execute function public.listings_touch_updated_at();

-- Media bucket for listing photos, public read, owner write.
insert into storage.buckets (id, name, public)
values ('listing-media', 'listing-media', true)
on conflict (id) do nothing;

-- Owners write only their own objects in the bucket.
create policy listing_media_insert on storage.objects
  for insert to authenticated
  with check (bucket_id = 'listing-media' and owner = auth.uid());

create policy listing_media_update on storage.objects
  for update to authenticated
  using (bucket_id = 'listing-media' and owner = auth.uid());

create policy listing_media_delete on storage.objects
  for delete to authenticated
  using (bucket_id = 'listing-media' and owner = auth.uid());
