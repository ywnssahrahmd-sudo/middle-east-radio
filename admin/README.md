# Shaghl admin panel (static web, ar / ckb / en)

Plain HTML + JS, no build step. It talks to Supabase with the publishable key and the staff member's own login; every action is checked by RLS (migrations 0002, 0007, 0008), so a normal user who opens the page can sign in but sees nothing.

1. Apply migrations 0007 and 0008 in the Supabase SQL editor.
2. Create the first admin: sign up in the app (or Supabase Auth > Users), then in the SQL editor run
   `insert into admin_users (user_id, role) select id, 'admin' from auth.users where email = 'YOU@EXAMPLE.COM';`
3. Copy `config.example.js` to `config.js`, fill in the project URL and the `sb_publishable_` key. Never put `service_role` here.
4. Host the folder on any static host (Cloudflare Pages, Netlify, Vercel, GitHub Pages) or test locally with `python3 -m http.server`.
5. Sign in with the admin email and password. Further staff are added from the Staff tab (they need an app account first). Moderators only see the sections whose permission keys they hold: users, jobs, companies, posts, reports, verification, categories, settings.

The Word filter tab manages the banned-words list and needs migration 0015 applied (the app rejects matching posts/comments server-side).

Not in v1: revenue and subscriptions (deferred), AdMob numbers (read them in the AdMob console), a separate ban state (suspend is the ban).

## v2 changes
- Fixed a syntax error in the Word filter section that stopped the whole panel loading.
- Palette: primary #0880BF, yellow accent, red for danger, green only on the verified badge. Cairo font.
- Sign-in is limited to the super admin id in config.js (adminUserId) AND an admin_users row.
- Users: filters (type/verified/suspended), details dialog. New Locations section (19 governorates, 111 areas, edit/add/delete areas).
- Localized stat labels and statuses (ar/ckb/en).
