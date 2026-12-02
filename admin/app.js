const cfg = window.ADMIN_CONFIG || {};
const ADMIN_ID = cfg.adminUserId || '';
const sb = window.__SB_TEST_CLIENT || (await import('https://esm.sh/@supabase/supabase-js@2')).createClient(cfg.supabaseUrl, cfg.supabaseKey);

// ---------- i18n (ar / ckb / en) ----------
const L = {
  ar: { locations: 'المواقع', governorate: 'المحافظة', area: 'المنطقة', areas: 'المناطق', view: 'عرض', close: 'إغلاق', type: 'النوع', all: 'الكل', verifiedOnly: 'الموثقون', suspendedOnly: 'الموقوفون', verified: 'موثق', suspended: 'موقوف', adminOnly: 'الدخول للمشرف العام فقط.', comments: 'التعليقات', statUsers: 'المستخدمون', stat_new: 'جدد (7 أيام)', stat_experts: 'خبراء', stat_beginners: 'مبتدئون', stat_graduates: 'خريجون', stat_skilled: 'أصحاب مهارة', stat_apps: 'الطلبات', stat_reports: 'بلاغات مفتوحة', stat_ver: 'توثيق معلّق', visible: 'ظاهر', hidden: 'مخفي', active: 'نشط', inactive: 'غير نشط', staffNote: 'يجب أن يكون للشخص حساب في التطبيق.', next: 'التالي', prev: 'السابق', details: 'التفاصيل', dir: 'rtl', title: 'لوحة إدارة شغل', email: 'البريد', password: 'كلمة المرور', signin: 'دخول', signout: 'خروج',
    denied: 'هذا الحساب ليس من فريق الإدارة.', stats: 'الإحصائيات', users: 'المستخدمون', jobs: 'الوظائف', companies: 'الشركات',
    posts: 'المنشورات', reports: 'البلاغات', verification: 'طلبات التوثيق', categories: 'التصنيفات', revenue: 'الإيرادات',
    settings: 'الإعدادات', staff: 'الفريق', search: 'بحث', name: 'الاسم', status: 'الحالة', actions: 'إجراءات', suspend: 'إيقاف',
    unsuspend: 'رفع الإيقاف', verify: 'توثيق', unverify: 'إلغاء التوثيق', del: 'حذف', hide: 'إخفاء', show: 'إظهار', activate: 'تفعيل',
    deactivate: 'تعطيل', feature: 'تمييز', unfeature: 'إلغاء التمييز', approve: 'قبول', reject: 'رفض', add: 'إضافة', save: 'حفظ',
    confirm: 'هل أنت متأكد؟', none: 'لا توجد بيانات', noperm: 'لا تملك صلاحية هذا القسم.', revenueNote: 'الإيرادات والاشتراكات مؤجلة في النسخة الأولى. إحصائيات AdMob تظهر في لوحة AdMob نفسها.',
    words: 'فلترة الكلمات', word: 'الكلمة', addWord: 'أضف كلمة', wordsNote: 'الكلمات هنا تُرفض تلقائياً في المنشورات والتعليقات، حتى مع التمويه بالتشكيل أو التطويل أو تباعد الأحرف.',
    role: 'الدور', perms: 'الصلاحيات', open: 'مفتوح', in_review: 'قيد المراجعة', resolved: 'تم الحل', dismissed: 'مرفوض', target: 'الهدف', reason: 'السبب', date: 'التاريخ', key: 'المفتاح', value: 'القيمة', ban: 'الحظر = الإيقاف' },
  ckb: { locations: 'شوێنەکان', governorate: 'پارێزگا', area: 'ناوچە', areas: 'ناوچەکان', view: 'پیشاندان', close: 'داخستن', type: 'جۆر', all: 'هەموو', verifiedOnly: 'پشتڕاستکراوەکان', suspendedOnly: 'ڕاگیراوەکان', verified: 'پشتڕاستکراوە', suspended: 'ڕاگیراوە', adminOnly: 'تەنها بۆ بەڕێوەبەری گشتی.', comments: 'لێدوانەکان', stat_new: 'نوێ (٧ ڕۆژ)', stat_experts: 'شارەزایان', stat_beginners: 'سەرەتاییەکان', stat_graduates: 'دەرچووان', stat_skilled: 'خاوەن پیشە', stat_apps: 'داواکارییەکان', stat_reports: 'ڕاپۆرتی کراوە', stat_ver: 'پشتڕاستکردنەوەی چاوەڕوان', visible: 'دیار', hidden: 'شاراوە', active: 'چالاک', inactive: 'ناچالاک', staffNote: 'دەبێت هەژمارێکی لە ئەپەکەدا هەبێت.', details: 'وردەکاری', dir: 'rtl', title: 'پانێڵی بەڕێوەبردنی شغل', email: 'ئیمەیڵ', password: 'وشەی نهێنی', signin: 'چوونەژوورەوە', signout: 'دەرچوون',
    denied: 'ئەم هەژمارە لە تیمی بەڕێوەبردن نییە.', stats: 'ئامار', users: 'بەکارهێنەران', jobs: 'کارەکان', companies: 'کۆمپانیاکان',
    posts: 'پۆستەکان', reports: 'ڕاپۆرتەکان', verification: 'داواکاری پشتڕاستکردنەوە', categories: 'پۆلەکان', revenue: 'داهات',
    settings: 'ڕێکخستنەکان', staff: 'تیم', search: 'گەڕان', name: 'ناو', status: 'دۆخ', actions: 'کردارەکان', suspend: 'ڕاگرتن',
    unsuspend: 'لابردنی ڕاگرتن', verify: 'پشتڕاستکردنەوە', unverify: 'هەڵوەشاندنەوەی پشتڕاستکردنەوە', del: 'سڕینەوە', hide: 'شاردنەوە', show: 'پیشاندان', activate: 'چالاککردن',
    deactivate: 'ناچالاککردن', feature: 'تایبەتکردن', unfeature: 'لابردنی تایبەت', approve: 'قبوڵکردن', reject: 'ڕەتکردنەوە', add: 'زیادکردن', save: 'پاشەکەوتکردن',
    confirm: 'دڵنیایت؟', none: 'هیچ داتایەک نییە', noperm: 'مۆڵەتی ئەم بەشەت نییە.', revenueNote: 'داهات و بەشداریکردن لە وەشانی یەکەمدا دواخراون. ئاماری AdMob لە خودی AdMob دا دەبینرێت.',
    words: 'فلتەری وشەکان', word: 'وشەکە', addWord: 'وشە زیادبکە', wordsNote: 'ئەم وشانە بە شێوەی ئۆتۆماتیکی لە پۆست و لێدوانەکاندا ڕەتدەبنەوە، تەنانەت بە شاردنەوەی بە تەشکیل یان درێژکردنەوەش.',
    role: 'ڕۆڵ', perms: 'مۆڵەتەکان', open: 'کراوە', in_review: 'لە پێداچوونەوەدا', resolved: 'چارەسەرکرا', dismissed: 'ڕەتکرایەوە', target: 'ئامانج', reason: 'هۆکار', date: 'بەروار', key: 'کلیل', value: 'نرخ', ban: 'ڕاگرتن = قەدەغەکردن' },
  en: { locations: 'Locations', governorate: 'Governorate', area: 'Area', areas: 'Areas', view: 'View', close: 'Close', type: 'Type', all: 'All', verifiedOnly: 'Verified', suspendedOnly: 'Suspended', verified: 'Verified', suspended: 'Suspended', adminOnly: 'Sign-in is for the super admin only.', comments: 'Comments', stat_new: 'New (7d)', stat_experts: 'Experts', stat_beginners: 'Beginners', stat_graduates: 'Graduates', stat_skilled: 'Skilled', stat_apps: 'Applications', stat_reports: 'Open reports', stat_ver: 'Pending verification', visible: 'Visible', hidden: 'Hidden', active: 'Active', inactive: 'Inactive', staffNote: 'The person must already have an account in the app.', details: 'Details', dir: 'ltr', title: 'Shaghl Admin', email: 'Email', password: 'Password', signin: 'Sign in', signout: 'Sign out',
    denied: 'This account is not part of the admin team.', stats: 'Stats', users: 'Users', jobs: 'Jobs', companies: 'Companies',
    posts: 'Posts', reports: 'Reports', verification: 'Verification', categories: 'Categories', revenue: 'Revenue',
    settings: 'Settings', staff: 'Staff', search: 'Search', name: 'Name', status: 'Status', actions: 'Actions', suspend: 'Suspend',
    unsuspend: 'Unsuspend', verify: 'Verify', unverify: 'Unverify', del: 'Delete', hide: 'Hide', show: 'Show', activate: 'Activate',
    deactivate: 'Deactivate', feature: 'Feature', unfeature: 'Unfeature', approve: 'Approve', reject: 'Reject', add: 'Add', save: 'Save',
    confirm: 'Are you sure?', none: 'No data', noperm: 'You do not have permission for this section.', revenueNote: 'Revenue and subscriptions are deferred in v1. AdMob numbers live in the AdMob console.',
    words: 'Word filter', word: 'Word', addWord: 'Add word', wordsNote: 'Words listed here are rejected automatically in posts and comments, even when obfuscated with diacritics, tatweel, or spaced letters.',
    role: 'Role', perms: 'Permissions', open: 'Open', in_review: 'In review', resolved: 'Resolved', dismissed: 'Dismissed', target: 'Target', reason: 'Reason', date: 'Date', key: 'Key', value: 'Value', ban: 'Ban = suspend' },
};
let lang = localStorage.getItem('admin_lang') || 'ar';
const t = (k) => (L[lang] && L[lang][k]) || k;

// ---------- tiny safe DOM helper (never innerHTML with data) ----------
function h(tag, attrs = {}, ...kids) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(attrs || {})) {
    if (k === 'class') e.className = v;
    else if (k.startsWith('on')) e.addEventListener(k.slice(2), v);
    else if (v !== undefined && v !== null && v !== false) e.setAttribute(k, v === true ? '' : v);
  }
  for (const c of kids.flat()) if (c !== null && c !== undefined && c !== false) e.append(c.nodeType ? c : document.createTextNode(String(c)));
  return e;
}
const root = document.getElementById('app');
const fmt = (d) => (d ? new Date(d).toLocaleString(lang === 'en' ? 'en-GB' : 'ar-IQ') : '');
const okConfirm = () => window.confirm(t('confirm'));

let staff = null;      // my admin_users row
let current = (location.hash || '#stats').slice(1);

const SECTIONS = [
  ['stats', null], ['users', 'users'], ['jobs', 'jobs'], ['companies', 'companies'], ['posts', 'posts'],
  ['reports', 'reports'], ['words', 'words'], ['verification', 'verification'], ['categories', 'categories'], ['locations', 'categories'], ['revenue', null],
  ['settings', 'settings'], ['staff', '__super'],
];
const can = (perm) => !perm || (staff && (staff.role === 'admin' || (perm !== '__super' && (staff.permissions || []).includes(perm))));

// ---------- auth ----------
async function boot() {
  document.documentElement.lang = lang; document.documentElement.dir = L[lang].dir;
  if (!cfg.supabaseUrl) { root.replaceChildren(h('p', { class: 'err' }, 'config.js is missing (see config.example.js)')); return; }
  const { data } = await sb.auth.getSession();
  if (!data.session) return renderLogin();
  const { data: row } = await sb.from('admin_users').select('*').eq('user_id', data.session.user.id).maybeSingle();
  if (ADMIN_ID && data.session.user.id !== ADMIN_ID) { await sb.auth.signOut(); return renderLogin(t('adminOnly')); }
  if (!row) { await sb.auth.signOut(); return renderLogin(t('denied')); }
  staff = row; renderShell();
}

function langPicker() {
  return h('select', { onchange: (e) => { lang = e.target.value; localStorage.setItem('admin_lang', lang); boot(); } },
    ['ar', 'ckb', 'en'].map((l) => h('option', { value: l, selected: l === lang }, { ar: 'العربية', ckb: 'کوردی', en: 'English' }[l])));
}

function renderLogin(msg) {
  const email = h('input', { type: 'email', placeholder: t('email'), autocomplete: 'username' });
  const pass = h('input', { type: 'password', placeholder: t('password'), autocomplete: 'current-password' });
  const err = h('div', { class: 'err' }, msg || '');
  const go = async () => {
    const { error } = await sb.auth.signInWithPassword({ email: email.value.trim(), password: pass.value });
    if (error) err.textContent = error.message; else boot();
  };
  pass.addEventListener('keydown', (e) => { if (e.key === 'Enter') go(); });
  root.replaceChildren(h('div', { class: 'login' }, h('h1', {}, t('title')), email, pass, h('button', { onclick: go }, t('signin')), err, langPicker()));
}

function renderShell() {
  const nav = h('nav', {}, SECTIONS.filter(([, p]) => can(p)).map(([k]) =>
    h('button', { class: k === current ? 'on' : '', onclick: () => { current = k; renderShell(); } }, t(k))),
    h('div', { style: 'flex:1' }), langPicker(),
    h('button', { onclick: async () => { await sb.auth.signOut(); staff = null; boot(); } }, t('signout')));
  const main = h('main', {}, h('h1', {}, t(current)));
  root.replaceChildren(h('div', { class: 'layout' }, nav, main));
  const perm = SECTIONS.find(([k]) => k === current)[1];
  if (!can(perm)) { main.append(h('p', { class: 'err' }, t('noperm'))); return; }
  VIEWS[current](main).catch((e) => main.append(h('p', { class: 'err' }, e.message || String(e))));
}

// ---------- helpers ----------
const act = (label, fn, danger) => h('button', { class: 'act' + (danger ? ' danger' : ''), onclick: async (e) => {
  if (danger && !okConfirm()) return;
  e.target.disabled = true;
  const { error } = await fn();
  if (error) alert(error.message); else renderShell();
} }, label);

function table(cols, rows) {
  if (!rows || !rows.length) return h('p', { class: 'note' }, t('none'));
  return h('table', {}, h('thead', {}, h('tr', {}, cols.map((c) => h('th', {}, c[0])))),
    h('tbody', {}, rows.map((r) => h('tr', {}, cols.map((c) => h('td', {}, c[1](r)))))));
}

// ---------- views ----------
const VIEWS = {
  async stats(main) {
    const { data, error } = await sb.rpc('admin_stats');
    if (error) throw error;
    const labels = { users: t('users'), new_users_7d: t('stat_new'), experts: t('stat_experts'), beginners: t('stat_beginners'), graduates: t('stat_graduates'), skilled: t('stat_skilled'),
      companies: t('companies'), jobs: t('jobs'), applications: t('stat_apps'), posts: t('posts'), open_reports: t('stat_reports'), pending_verifications: t('stat_ver') };
    main.append(h('div', { class: 'cards' }, Object.entries(data || {}).map(([k, v]) => h('div', { class: 'card' }, h('b', {}, v), labels[k] || k))));
  },

  async users(main) {
    const q = h('input', { placeholder: t('search') });
    const typ = h('select', {}, ['', 'individual', 'employer', 'company'].map((v) => h('option', { value: v }, v || t('all'))));
    const st = h('select', {}, [['', t('all')], ['verified', t('verifiedOnly')], ['suspended', t('suspendedOnly')]].map(([v, l]) => h('option', { value: v }, l)));
    const box = h('div');
    const detail = async (r) => {
      const { data: p } = await sb.from('profiles').select('*').eq('id', r.id).maybeSingle();
      const rows = Object.entries(p || r).filter(([, v]) => v !== null && v !== '' && typeof v !== 'object').map(([k, v]) => h('tr', {}, h('th', {}, k), h('td', {}, String(v))));
      const dlg = h('dialog', { class: 'dlg' }, h('h2', {}, r.full_name), h('table', {}, h('tbody', {}, rows)),
        h('div', { class: 'bar' }, h('button', { class: 'primary', onclick: () => { dlg.close(); dlg.remove(); } }, t('close'))));
      document.body.append(dlg); dlg.showModal();
    };
    const load = async () => {
      let query = sb.from('profiles').select('id,full_name,account_type,category,profession,is_verified,is_suspended,created_at').order('created_at', { ascending: false }).limit(100);
      if (q.value.trim()) query = query.ilike('full_name', `%${q.value.trim().replace(/[%,]/g, '')}%`);
      if (typ.value) query = query.eq('account_type', typ.value);
      if (st.value === 'verified') query = query.eq('is_verified', true);
      if (st.value === 'suspended') query = query.eq('is_suspended', true);
      const { data, error } = await query; if (error) throw error;
      box.replaceChildren(table([
        [t('name'), (r) => r.full_name], [t('type'), (r) => `${r.account_type}${r.category ? ' / ' + r.category : ''}`],
        [t('status'), (r) => [r.is_verified ? h('span', { class: 'tag ok' }, '✓ ' + t('verified')) : '', r.is_suspended ? h('span', { class: 'tag bad' }, t('suspended')) : '']],
        [t('date'), (r) => fmt(r.created_at)],
        [t('actions'), (r) => [
          h('button', { class: 'act', onclick: () => detail(r) }, t('view')),
          act(r.is_suspended ? t('unsuspend') : t('suspend'), () => sb.from('profiles').update({ is_suspended: !r.is_suspended }).eq('id', r.id)),
          act(r.is_verified ? t('unverify') : t('verify'), () => sb.from('profiles').update({ is_verified: !r.is_verified }).eq('id', r.id)),
        ]],
      ], data));
    };
    q.addEventListener('input', () => load()); typ.addEventListener('change', load); st.addEventListener('change', load);
    main.append(h('div', { class: 'bar' }, q, typ, st, h('span', { class: 'note' }, t('ban'))), box); await load();
  },

  async jobs(main) {
    const { data, error } = await sb.from('jobs').select('id,title,is_active,is_featured,created_at,posted_by').order('created_at', { ascending: false }).limit(100);
    if (error) throw error;
    main.append(table([[t('name'), (r) => r.title], [t('status'), (r) => [r.is_active ? 'active' : 'inactive', r.is_featured ? ' / featured' : '']], [t('date'), (r) => fmt(r.created_at)],
      [t('actions'), (r) => [
        act(r.is_active ? t('deactivate') : t('activate'), () => sb.from('jobs').update({ is_active: !r.is_active }).eq('id', r.id)),
        act(r.is_featured ? t('unfeature') : t('feature'), () => sb.from('jobs').update({ is_featured: !r.is_featured }).eq('id', r.id)),
        act(t('del'), () => sb.from('jobs').delete().eq('id', r.id), true)]]], data));
  },

  async companies(main) {
    const { data, error } = await sb.from('companies').select('id,name,field,is_verified,is_suspended,created_at').order('created_at', { ascending: false }).limit(100);
    if (error) throw error;
    main.append(table([[t('name'), (r) => r.name], ['field', (r) => r.field], [t('status'), (r) => [r.is_verified ? h('span', { class: 'tag ok' }, '✓ ' + t('verified')) : '', r.is_suspended ? h('span', { class: 'tag bad' }, t('suspended')) : '']],
      [t('actions'), (r) => [
        act(r.is_verified ? t('unverify') : t('verify'), () => sb.from('companies').update({ is_verified: !r.is_verified }).eq('id', r.id)),
        act(r.is_suspended ? t('unsuspend') : t('suspend'), () => sb.from('companies').update({ is_suspended: !r.is_suspended }).eq('id', r.id))]]], data));
  },

  async posts(main) {
    const { data, error } = await sb.from('posts').select('id,body,is_hidden,created_at,author_id').order('created_at', { ascending: false }).limit(100);
    if (error) throw error;
    main.append(table([[t('name'), (r) => (r.body || '').slice(0, 160)], [t('status'), (r) => (r.is_hidden ? t('hidden') : t('visible'))], [t('date'), (r) => fmt(r.created_at)],
      [t('actions'), (r) => [
        act(r.is_hidden ? t('show') : t('hide'), () => sb.from('posts').update({ is_hidden: !r.is_hidden }).eq('id', r.id)),
        act(t('del'), () => sb.from('posts').delete().eq('id', r.id), true)]]], data));
    const c = await sb.from('comments').select('id,body,is_hidden,created_at').order('created_at', { ascending: false }).limit(50);
    if (c.error) throw c.error;
    main.append(h('h1', {}, t('comments')), table([[t('name'), (r) => (r.body || '').slice(0, 160)], [t('status'), (r) => (r.is_hidden ? t('hidden') : t('visible'))],
      [t('actions'), (r) => [act(r.is_hidden ? t('show') : t('hide'), () => sb.from('comments').update({ is_hidden: !r.is_hidden }).eq('id', r.id)),
        act(t('del'), () => sb.from('comments').delete().eq('id', r.id), true)]]], c.data));
  },

  async reports(main) {
    const { data, error } = await sb.from('reports').select('*').order('created_at', { ascending: false }).limit(100);
    if (error) throw error;
    const me = (await sb.auth.getUser()).data.user.id;
    const set = (r, status) => sb.from('reports').update({ status, handled_by: me }).eq('id', r.id);
    main.append(table([[t('target'), (r) => `${r.target}: ${r.target_id}`], [t('reason'), (r) => r.reason], [t('status'), (r) => t(r.status)], [t('date'), (r) => fmt(r.created_at)],
      [t('actions'), (r) => ['in_review', 'resolved', 'dismissed'].filter((s) => s !== r.status).map((s) => act(t(s), () => set(r, s)))]], data));
  },

  async words(main) {
    const { data, error } = await sb.from('banned_words').select('*').order('word');
    if (error) throw error;
    const input = h('input', { placeholder: t('word'), style: 'min-width:220px' });
    main.append(h('p', { class: 'note' }, t('wordsNote')));
    main.append(h('div', { class: 'bar' }, input, h('button', { class: 'primary', onclick: async () => {
      const w = input.value.trim(); if (!w) return;
      const r = await sb.from('banned_words').insert({ word: w });
      if (r.error) alert(r.error.message); else renderShell();
    } }, t('addWord'))));
    main.append(table([[t('word'), (r) => r.word], [t('date'), (r) => fmt(r.created_at)],
      [t('actions'), (r) => act(t('del'), () => sb.from('banned_words').delete().eq('id', r.id), true)]], data));
  },

  async verification(main) {
    const { data, error } = await sb.from('verification_requests').select('*').order('created_at', { ascending: false }).limit(100);
    if (error) throw error;
    const me = (await sb.auth.getUser()).data.user.id;
    const decide = async (r, status) => {
      const up = await sb.from('verification_requests').update({ status, reviewed_by: me, reviewed_at: new Date().toISOString() }).eq('id', r.id);
      if (up.error || status !== 'approved') return up;
      return r.subject === 'company' && r.company_id
        ? sb.from('companies').update({ is_verified: true }).eq('id', r.company_id)
        : sb.from('profiles').update({ is_verified: true }).eq('id', r.requester_id);
    };
    main.append(table([['subject', (r) => r.subject], [t('status'), (r) => r.status], ['evidence', (r) => (r.evidence_urls || []).filter((u) => /^https?:\/\//.test(u)).map((u, i) => h('a', { href: u, target: '_blank', rel: 'noopener noreferrer' }, `#${i + 1} `))],
      [t('date'), (r) => fmt(r.created_at)],
      [t('actions'), (r) => (r.status === 'pending' ? [act(t('approve'), () => decide(r, 'approved')), act(t('reject'), () => decide(r, 'rejected'), true)] : '')]], data));
  },

  async categories(main) {
    const { data, error } = await sb.from('categories').select('*').order('id'); if (error) throw error;
    const f = { ar: h('input', { placeholder: 'العربية' }), ckb: h('input', { placeholder: 'کوردی' }), en: h('input', { placeholder: 'English' }) };
    main.append(h('div', { class: 'bar' }, f.ar, f.ckb, f.en, h('button', { class: 'primary', onclick: async () => {
      if (!f.ar.value.trim() || !f.ckb.value.trim() || !f.en.value.trim()) return;
      const r = await sb.from('categories').insert({ name_ar: f.ar.value.trim(), name_ckb: f.ckb.value.trim(), name_en: f.en.value.trim() });
      if (r.error) alert(r.error.message); else renderShell();
    } }, t('add'))));
    const edit = (r, col) => h('input', { value: r[col], onchange: async (e) => {
      const u = await sb.from('categories').update({ [col]: e.target.value.trim() }).eq('id', r.id); if (u.error) alert(u.error.message);
    } });
    main.append(table([['AR', (r) => edit(r, 'name_ar')], ['CKB', (r) => edit(r, 'name_ckb')], ['EN', (r) => edit(r, 'name_en')], [t('status'), (r) => (r.is_active ? t('active') : t('inactive'))],
      [t('actions'), (r) => [act(r.is_active ? t('deactivate') : t('activate'), () => sb.from('categories').update({ is_active: !r.is_active }).eq('id', r.id)),
        act(t('del'), () => sb.from('categories').delete().eq('id', r.id), true)]]], data));
  },

  async locations(main) {
    const g = await sb.from('governorates').select('*').order('id'); if (g.error) throw g.error;
    const a = await sb.from('areas').select('*').order('id'); if (a.error) throw a.error;
    const counts = {}; for (const r of a.data) counts[r.governorate_id] = (counts[r.governorate_id] || 0) + 1;
    const nm = (r) => r['name_' + (lang === 'ckb' ? 'ckb' : lang === 'en' ? 'en' : 'ar')] || r.name_ar;
    const edit = (tbl, r, col) => h('input', { value: r[col], onchange: async (e) => {
      const u = await sb.from(tbl).update({ [col]: e.target.value.trim() }).eq('id', r.id); if (u.error) alert(u.error.message);
    } });
    main.append(h('p', { class: 'note' }, `${g.data.length} ${t('governorate')} / ${a.data.length} ${t('areas')}`));
    main.append(table([['#', (r) => r.id], ['AR', (r) => edit('governorates', r, 'name_ar')], ['CKB', (r) => edit('governorates', r, 'name_ckb')], ['EN', (r) => edit('governorates', r, 'name_en')], [t('areas'), (r) => counts[r.id] || 0],
      [t('actions'), (r) => h('button', { class: 'act', onclick: () => showAreas(r) }, t('view'))]], g.data));
    const box = h('div'); main.append(box);
    const showAreas = (gov) => {
      const f = { ar: h('input', { placeholder: 'العربية' }), ckb: h('input', { placeholder: 'کوردی' }), en: h('input', { placeholder: 'English' }) };
      box.replaceChildren(h('h1', {}, `${t('areas')}: ${nm(gov)}`),
        h('div', { class: 'bar' }, f.ar, f.ckb, f.en, h('button', { class: 'primary', onclick: async () => {
          if (!f.ar.value.trim() || !f.en.value.trim()) return;
          const r = await sb.from('areas').insert({ governorate_id: gov.id, name_ar: f.ar.value.trim(), name_ckb: f.ckb.value.trim() || f.ar.value.trim(), name_en: f.en.value.trim() });
          if (r.error) alert(r.error.message); else renderShell();
        } }, t('add'))),
        table([['AR', (r) => edit('areas', r, 'name_ar')], ['CKB', (r) => edit('areas', r, 'name_ckb')], ['EN', (r) => edit('areas', r, 'name_en')],
          [t('actions'), (r) => act(t('del'), () => sb.from('areas').delete().eq('id', r.id), true)]], a.data.filter((r) => r.governorate_id === gov.id)));
      box.scrollIntoView();
    };
  },

  async revenue(main) { main.append(h('p', {}, t('revenueNote'))); },

  async settings(main) {
    const { data, error } = await sb.from('app_settings').select('*').order('key'); if (error) throw error;
    const k = h('input', { placeholder: t('key') }); const v = h('textarea', { rows: 3, placeholder: t('value') + ' (JSON)' });
    main.append(h('div', { class: 'bar' }, k, v, h('button', { class: 'primary', onclick: async () => {
      let val; try { val = JSON.parse(v.value); } catch { alert('JSON?'); return; }
      const r = await sb.from('app_settings').upsert({ key: k.value.trim(), value: val, updated_at: new Date().toISOString() });
      if (r.error) alert(r.error.message); else renderShell();
    } }, t('save'))));
    main.append(table([[t('key'), (r) => r.key], [t('value'), (r) => h('code', {}, JSON.stringify(r.value))], [t('date'), (r) => fmt(r.updated_at)],
      [t('actions'), (r) => act(t('del'), () => sb.from('app_settings').delete().eq('key', r.key), true)]], data));
  },

  async staff(main) {
    const { data, error } = await sb.rpc('admin_list_staff'); if (error) throw error;
    const keys = ['users', 'jobs', 'companies', 'posts', 'reports', 'words', 'verification', 'categories', 'settings'];
    const em = h('input', { type: 'email', placeholder: t('email') });
    const role = h('select', {}, h('option', { value: 'moderator' }, 'moderator'), h('option', { value: 'admin' }, 'admin'));
    const boxes = keys.map((p) => h('label', {}, h('input', { type: 'checkbox', value: p }), ' ' + p + ' '));
    main.append(h('div', { class: 'bar' }, em, role, boxes, h('button', { class: 'primary', onclick: async () => {
      const perms = boxes.map((b) => b.firstChild).filter((i) => i.checked).map((i) => i.value);
      const r = await sb.rpc('admin_set_moderator', { p_email: em.value.trim(), p_role: role.value, p_permissions: perms });
      if (r.error) alert(r.error.message); else renderShell();
    } }, t('add'))), h('p', { class: 'note' }, t('staffNote')));
    main.append(table([[t('email'), (r) => r.email], [t('name'), (r) => r.full_name], [t('role'), (r) => r.role], [t('perms'), (r) => (r.permissions || []).join(', ')],
      [t('actions'), (r) => act(t('del'), () => sb.from('admin_users').delete().eq('user_id', r.user_id), true)]], data));
  },
};

boot();
