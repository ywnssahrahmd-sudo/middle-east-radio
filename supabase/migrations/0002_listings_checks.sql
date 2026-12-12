-- Follow-up: enforce in the database the same values the app enforces.
-- Applied statement-by-statement through the Supabase SQL editor
-- (the editor mangles pastes above ~400 chars), then verified.
--
-- Note: 0001's inline column checks did not land on the live table
-- (purpose/property_type/title were also missing), so they are added here
-- as named constraints, along with price/status which had been added earlier.

alter table public.listings add constraint listings_purpose_chk check (purpose in ('sale','rent'));
alter table public.listings add constraint listings_ptype_chk check (property_type in ('apartment','house','land','shop','office'));
alter table public.listings add constraint listings_title_chk check (char_length(title) between 3 and 80);
alter table public.listings add constraint listings_area_chk check (area_sqm is null or area_sqm > 0);
alter table public.listings add constraint listings_rooms_chk check (rooms is null or rooms between 0 and 30);
alter table public.listings add constraint listings_baths_chk check (baths is null or baths between 0 and 20);
