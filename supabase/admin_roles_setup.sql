-- =====================================================================
-- AniStream Owner / Admin Role Security Setup (Run in Supabase SQL Editor)
-- =====================================================================
-- Safe to run multiple times (idempotent).
-- After running this script, set YOUR account as OWNER:
--   UPDATE public.profiles SET role = 'owner' WHERE email = 'YOUR_EMAIL@gmail.com';
-- =====================================================================

-- 1. Ensure public.profiles has email, display_name, avatar_url, role
CREATE TABLE IF NOT EXISTS public.profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    email TEXT,
    display_name TEXT,
    avatar_url TEXT,
    role TEXT NOT NULL DEFAULT 'user',
    created_at TIMESTAMPTZ DEFAULT now()
);

ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS email TEXT;
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS display_name TEXT;
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS avatar_url TEXT;
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS role TEXT NOT NULL DEFAULT 'user';
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ DEFAULT now();

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;

-- 2. Enforce valid roles ('user', 'admin', 'owner')
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'profiles_role_check'
    ) THEN
        ALTER TABLE public.profiles
            ADD CONSTRAINT profiles_role_check CHECK (role IN ('user', 'admin', 'owner'));
    END IF;
END $$;

-- 3. Auto-create profile row on every new signup
CREATE OR REPLACE FUNCTION public.handle_new_user()
RETURNS TRIGGER
LANGUAGE plpgsql
SECURITY DEFINER SET search_path = public
AS $$
BEGIN
    INSERT INTO public.profiles (id, email, display_name, avatar_url, role)
    VALUES (
        NEW.id,
        NEW.email,
        COALESCE(NEW.raw_user_meta_data->>'full_name', NEW.raw_user_meta_data->>'display_name', split_part(NEW.email, '@', 1)),
        COALESCE(NEW.raw_user_meta_data->>'avatar_url', NEW.raw_user_meta_data->>'picture'),
        'user'
    )
    ON CONFLICT (id) DO UPDATE SET
        email = EXCLUDED.email,
        display_name = COALESCE(NULLIF(public.profiles.display_name, ''), EXCLUDED.display_name),
        avatar_url = COALESCE(public.profiles.avatar_url, EXCLUDED.avatar_url);
    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS on_auth_user_created ON auth.users;
CREATE TRIGGER on_auth_user_created
    AFTER INSERT ON auth.users
    FOR EACH ROW EXECUTE FUNCTION public.handle_new_user();

-- Backfill existing auth users into public.profiles
INSERT INTO public.profiles (id, email, display_name, avatar_url, role)
SELECT
    u.id,
    u.email,
    COALESCE(u.raw_user_meta_data->>'full_name', u.raw_user_meta_data->>'display_name', split_part(u.email, '@', 1)),
    COALESCE(u.raw_user_meta_data->>'avatar_url', u.raw_user_meta_data->>'picture'),
    'user'
FROM auth.users u
ON CONFLICT (id) DO NOTHING;

-- 4. Security-definer helper functions (avoid RLS recursion)
CREATE OR REPLACE FUNCTION public.current_user_role()
RETURNS TEXT
LANGUAGE sql
STABLE
SECURITY DEFINER SET search_path = public
AS $$
    SELECT role FROM public.profiles WHERE id = auth.uid();
$$;

CREATE OR REPLACE FUNCTION public.is_admin()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER SET search_path = public
AS $$
    SELECT COALESCE(public.current_user_role() IN ('admin', 'owner'), false);
$$;

CREATE OR REPLACE FUNCTION public.is_owner()
RETURNS BOOLEAN
LANGUAGE sql
STABLE
SECURITY DEFINER SET search_path = public
AS $$
    SELECT COALESCE(public.current_user_role() = 'owner', false);
$$;

-- 5. Policies for public.profiles
DROP POLICY IF EXISTS "Users can read own profile or owner reads all" ON public.profiles;
CREATE POLICY "Users can read own profile or owner reads all"
    ON public.profiles FOR SELECT
    USING (auth.uid() = id OR public.is_owner());

DROP POLICY IF EXISTS "Users can update own non-role fields" ON public.profiles;
CREATE POLICY "Users can update own non-role fields"
    ON public.profiles FOR UPDATE
    USING (auth.uid() = id)
    WITH CHECK (auth.uid() = id AND role = public.current_user_role());

DROP POLICY IF EXISTS "Only owner can update member roles" ON public.profiles;
CREATE POLICY "Only owner can update member roles"
    ON public.profiles FOR UPDATE
    USING (public.is_owner())
    WITH CHECK (public.is_owner() AND role IN ('user', 'admin', 'owner'));

-- 6. Admin/Owner write policies for content tables
-- (Run only if you want strict database-side protection for the app's Admin Panel)
ALTER TABLE public.anime ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read anime" ON public.anime;
CREATE POLICY "Public read anime" ON public.anime FOR SELECT USING (true);
DROP POLICY IF EXISTS "Admin write anime" ON public.anime;
CREATE POLICY "Admin write anime" ON public.anime FOR ALL
    USING (public.is_admin()) WITH CHECK (public.is_admin());

ALTER TABLE public.episodes ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read episodes" ON public.episodes;
CREATE POLICY "Public read episodes" ON public.episodes FOR SELECT USING (true);
DROP POLICY IF EXISTS "Admin write episodes" ON public.episodes;
CREATE POLICY "Admin write episodes" ON public.episodes FOR ALL
    USING (public.is_admin()) WITH CHECK (public.is_admin());

ALTER TABLE public.language_episodes ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read language_episodes" ON public.language_episodes;
CREATE POLICY "Public read language_episodes" ON public.language_episodes FOR SELECT USING (true);
DROP POLICY IF EXISTS "Admin write language_episodes" ON public.language_episodes;
CREATE POLICY "Admin write language_episodes" ON public.language_episodes FOR ALL
    USING (public.is_admin()) WITH CHECK (public.is_admin());

ALTER TABLE public.episode_links ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read episode_links" ON public.episode_links;
CREATE POLICY "Public read episode_links" ON public.episode_links FOR SELECT USING (true);
DROP POLICY IF EXISTS "Admin write episode_links" ON public.episode_links;
CREATE POLICY "Admin write episode_links" ON public.episode_links FOR ALL
    USING (public.is_admin()) WITH CHECK (public.is_admin());

ALTER TABLE public.announcement_popup ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read announcement_popup" ON public.announcement_popup;
CREATE POLICY "Public read announcement_popup" ON public.announcement_popup FOR SELECT USING (true);
DROP POLICY IF EXISTS "Admin write announcement_popup" ON public.announcement_popup;
CREATE POLICY "Admin write announcement_popup" ON public.announcement_popup FOR ALL
    USING (public.is_admin()) WITH CHECK (public.is_admin());

ALTER TABLE public.anime_comments ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS "Public read comments" ON public.anime_comments;
CREATE POLICY "Public read comments" ON public.anime_comments FOR SELECT USING (true);
DROP POLICY IF EXISTS "Auth users insert own comments" ON public.anime_comments;
CREATE POLICY "Auth users insert own comments" ON public.anime_comments FOR INSERT
    WITH CHECK (auth.uid() = user_id);
DROP POLICY IF EXISTS "Admin moderate comments" ON public.anime_comments;
CREATE POLICY "Admin moderate comments" ON public.anime_comments FOR UPDATE
    USING (public.is_admin()) WITH CHECK (public.is_admin());
DROP POLICY IF EXISTS "Admin delete comments" ON public.anime_comments;
CREATE POLICY "Admin delete comments" ON public.anime_comments FOR DELETE
    USING (public.is_admin() OR auth.uid() = user_id);

-- =====================================================================
-- IMPORTANT: Uncomment & replace with YOUR email, then run this line:
-- UPDATE public.profiles SET role = 'owner' WHERE email = 'YOUR_EMAIL@gmail.com';
-- =====================================================================
