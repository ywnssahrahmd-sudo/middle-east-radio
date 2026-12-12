-- 0003_listing_media_privacy.sql
-- Security gate for the property surface (Dec 12 2026). Applied through the
-- SQL editor statement by statement and verified against the live project
-- with two throwaway accounts.
--
-- What was wrong before (reproduced):
--   * listing-media was a PUBLIC bucket, so /object/public/... served any photo
--     to anyone with no auth, whether or not a listing existed.
--   * Photos stayed readable after the listing was hidden or deleted.
--   * Any signed-in user could upload into another user's prefix.
--   * public.listings_guard_paid() read profiles.role, a column that does not
--     exist, so EVERY listing insert failed with 42703.

-- 1. The guard must read the real admin flag.
create or replace function public.listings_guard_paid() returns trigger
language plpgsql security definer set search_path = public as $$
begin
  if coalesce((select is_admin from public.profiles where id = auth.uid()), false) then
    return new;
  end if;
  if tg_op = 'UPDATE' then
    new.is_paid := old.is_paid;
    new.paid_until := old.paid_until;
  else
    new.is_paid := false;
    new.paid_until := null;
  end if;
  return new;
end $$;

-- 2. Photos are private. Path convention: <owner_id>/<listing_id>/<file>.
update storage.buckets set public = false where id = 'listing-media';

-- 3. Owner-only writes, and only inside the caller's own prefix.
drop policy if exists listing_media_insert on storage.objects;
create policy listing_media_insert on storage.objects
  for insert to authenticated
  with check (bucket_id = 'listing-media' and owner = auth.uid()
              and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists listing_media_update on storage.objects;
create policy listing_media_update on storage.objects
  for update to authenticated
  using (bucket_id = 'listing-media' and owner = auth.uid()
         and (storage.foldername(name))[1] = auth.uid()::text)
  with check (bucket_id = 'listing-media' and owner = auth.uid()
              and (storage.foldername(name))[1] = auth.uid()::text);

drop policy if exists listing_media_delete on storage.objects;
create policy listing_media_delete on storage.objects
  for delete to authenticated
  using (bucket_id = 'listing-media' and owner = auth.uid()
         and (storage.foldername(name))[1] = auth.uid()::text);

-- 4. Reads: the owner always, everyone else only for photos of an ACTIVE listing.
drop policy if exists listing_media_read on storage.objects;
create policy listing_media_read on storage.objects
  for select to authenticated
  using (bucket_id = 'listing-media' and (
    owner = auth.uid()
    or exists (select 1 from public.listings l
               where l.id::text = (storage.foldername(name))[2]
                 and l.status = 'active')));

-- 5. Orphan reporting. Deleting storage rows from SQL is blocked by Supabase
--    ("Direct deletion from storage tables is not allowed"), so the app rolls
--    back its own uploads and this function lists what an admin should sweep
--    through the Storage API.
create or replace function public.orphan_listing_media(older_than interval default '1 hour')
returns table(name text) language sql security definer set search_path = public as $$
  select o.name from storage.objects o
  where o.bucket_id = 'listing-media' and o.created_at < now() - older_than
    and not exists (select 1 from public.listings l
                    where l.id::text = (storage.foldername(o.name))[2]);
$$;

-- RUNNING THE ORPHAN SWEEP
-- Deletion of storage rows is blocked in SQL ("Direct deletion from storage
-- tables is not allowed. Use the Storage API instead."), and pg_cron is not
-- installed on this project. So the sweep is an ADMIN ACTION, not a scheduled
-- database job: call public.orphan_listing_media() to list objects whose
-- listing row is gone, then delete them through the Storage API with an admin
-- token (the listing_media_admin_delete policy lets an is_admin caller delete
-- any object in the bucket). The app also rolls back its own uploads when the
-- insert fails, so orphans only appear after a crash mid-post.
