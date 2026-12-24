# AniStream Android App

Official native Android app for **[anistreamhindi.in](https://anistreamhindi.in/)**, built with **Kotlin + Jetpack Compose + Material 3 + Media3 ExoPlayer**.

## Features
- **Exact Website Dark Glass UI:** `#040508` background with ambient radial glows, `#FF003C` / `#FF2A5F` crimson accents, glass cards, and bundled **Plus Jakarta Sans** typography.
- **Custom App Logo:** Uses your uploaded AniStream logo as the Android adaptive launcher icon and header badge.
- **Exact 5-Button Bottom Dock:** **Home**, **Ongoing**, **Series**, **Movies**, **Profile** (no Fan Dub anywhere in the app).
- **Home Screen Order:**
  1. Header with **PRO AniStream** logo
  2. Hero: *"Your Anime Universe. In Hindi."* with **Explore Series** & **Anime Movies**
  3. Auto-playing Banner Slider with left/right arrows & dots
  4. Language Filter (`Hindi`, `English`, `Japanese`, `Tamil`, `Telugu`, `All Languages`) + Genre Filter
  5. **Join AniStream Telegram** card (`https://t.me/Anistream_hindi`)
  6. **Ongoing Series** carousel
  7. **Anime Series** carousel
  8. **Anime Movies** carousel
  9. **All Anime Catalog** with search, 3-column grid, and pagination
  10. **Announcement Popup** with **Got it** button
- **Anime Details & Comments:** Banner, overlapping poster, genre/language/status chips, Share & Like, paginated 4-column episode grid, Comments with **Admin Reply**, and Recommendations.
- **Dual-Engine Video Player:** Media3 **ExoPlayer** for direct streams + **WebView** for embed players (`abyssplayer`, etc.), fullscreen toggle, Audio Language pills, Quality pills, Download button, 5-column Episode Selector, and *Watch More Anime*.
- **Owner & Admin Dashboard (inside Profile):**
  - Strictly hidden from normal users — only visible to `owner` and `admin`.
  - **Overview:** Live stats from Supabase.
  - **Anime CRUD:** Add, edit, search, delete anime.
  - **Episodes & Streams CRUD:** Add standard episodes, multi-language episodes, and quality/download server links.
  - **Popup Manager:** Toggle and update the live announcement popup.
  - **Comment Moderation:** Reply as Admin or delete comments.
  - **Admins (Owner Only):** Promote users to `admin` or remove admin access.

---

## Step-by-Step Setup for Beginners

### 1. Download & Install the APK
1. Open the **Releases** tab of this GitHub repository.
2. Download the latest **`AniStream-v1.0.x.apk`**.
3. Open it on your Android phone (allow *Install unknown apps* if prompted).

### 2. Enable Owner & Admin Roles in Supabase
1. Open your Supabase Dashboard → **SQL Editor**.
2. Copy and run the entire file [`supabase/admin_roles_setup.sql`](supabase/admin_roles_setup.sql).
3. Run this single line with **your own email** (sign up in the app first if needed):
   ```sql
   UPDATE public.profiles SET role = 'owner' WHERE email = 'YOUR_EMAIL@gmail.com';
   ```
4. Re-open the **Profile** tab in the app — you will now see **Owner & Admin Dashboard**!
5. Inside **Owner & Admin Dashboard → Admins**, you can make any signed-up user an **Admin** with one tap. Normal users never see the dashboard.

### 3. Google Sign-In Setup (Optional)
In Supabase Dashboard → **Authentication → URL Configuration → Redirect URLs**, add:
```text
anistream://auth/callback
```

### 4. Security Note & Changing Supabase Keys
- **Never** put your Supabase `sb_secret_...` key in the app or GitHub! If it was ever shared, rotate it in **Supabase Dashboard → Project Settings → API Keys**.
- To override the Supabase URL or **publishable** key for future GitHub Actions builds, go to **GitHub Repo → Settings → Secrets and variables → Actions** and add:
  - `SUPABASE_URL`
  - `SUPABASE_ANON_KEY` (your **publishable** key only)
