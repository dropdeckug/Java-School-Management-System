-- ============================================================================
-- School Management System - PostgreSQL Schema for Supabase
-- Run this entire script in the Supabase SQL Editor.
-- ============================================================================

-- Enable UUID generation (usually enabled by default in Supabase)
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ----------------------------------------------------------------------------
-- 1. TEACHERS TABLE
-- One teacher can manage multiple school classes (1-to-Many).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.teachers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 2. PARENTS TABLE
-- One parent/guardian can have multiple students (1-to-Many).
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.parents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    email VARCHAR(150) NULL,
    address VARCHAR(255) NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 3. SCHOOL_CLASSES TABLE
-- References teachers(id). If a teacher is deleted, teacher_id becomes NULL.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.school_classes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    class_name VARCHAR(100) NOT NULL UNIQUE,
    teacher_id UUID NULL REFERENCES public.teachers(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 4. STUDENTS TABLE
-- References school_classes(id) and parents(id).
-- If a class or parent is deleted, the foreign key becomes NULL.
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS public.students (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    admission_number VARCHAR(50) NOT NULL UNIQUE,
    class_id UUID NULL REFERENCES public.school_classes(id) ON DELETE SET NULL,
    parent_id UUID NULL REFERENCES public.parents(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Helpful indexes for foreign key lookups
CREATE INDEX IF NOT EXISTS idx_school_classes_teacher_id ON public.school_classes(teacher_id);
CREATE INDEX IF NOT EXISTS idx_students_class_id ON public.students(class_id);
CREATE INDEX IF NOT EXISTS idx_students_parent_id ON public.students(parent_id);

-- ----------------------------------------------------------------------------
-- 5. ROW LEVEL SECURITY (RLS)
--
-- IMPORTANT SECURITY NOTE:
-- Never place the Supabase `service_role` key inside an Android app!
-- The Android app uses ONLY the public `anon` key.
--
-- For a beginner demonstration project without user login, the policies below
-- allow CRUD access to the `anon` role.
--
-- In a real production school app:
-- 1. Enable Supabase Auth (email/password login for school staff).
-- 2. Replace `TO anon` with `TO authenticated` (and optionally check user roles).
-- ----------------------------------------------------------------------------
ALTER TABLE public.teachers ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.parents ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.school_classes ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.students ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Allow demo access to teachers" ON public.teachers;
CREATE POLICY "Allow demo access to teachers"
    ON public.teachers
    FOR ALL
    TO anon, authenticated
    USING (true)
    WITH CHECK (true);

DROP POLICY IF EXISTS "Allow demo access to parents" ON public.parents;
CREATE POLICY "Allow demo access to parents"
    ON public.parents
    FOR ALL
    TO anon, authenticated
    USING (true)
    WITH CHECK (true);

DROP POLICY IF EXISTS "Allow demo access to school_classes" ON public.school_classes;
CREATE POLICY "Allow demo access to school_classes"
    ON public.school_classes
    FOR ALL
    TO anon, authenticated
    USING (true)
    WITH CHECK (true);

DROP POLICY IF EXISTS "Allow demo access to students" ON public.students;
CREATE POLICY "Allow demo access to students"
    ON public.students
    FOR ALL
    TO anon, authenticated
    USING (true)
    WITH CHECK (true);

-- ----------------------------------------------------------------------------
-- 6. SAMPLE DATA
-- Fixed UUIDs are used here so re-running the script is safe and predictable.
-- ----------------------------------------------------------------------------

-- Sample Teachers
INSERT INTO public.teachers (id, first_name, last_name, subject) VALUES
    ('11111111-1111-1111-1111-111111111101', 'John', 'Smith', 'Mathematics'),
    ('11111111-1111-1111-1111-111111111102', 'Sarah', 'Johnson', 'English'),
    ('11111111-1111-1111-1111-111111111103', 'Michael', 'Brown', 'Physics')
ON CONFLICT (id) DO NOTHING;

-- Sample Parents
INSERT INTO public.parents (id, first_name, last_name, phone_number, email, address) VALUES
    ('44444444-4444-4444-4444-444444444401', 'Robert', 'Walker', '+254712345601', 'robert.walker@example.com', '12 Oak Street'),
    ('44444444-4444-4444-4444-444444444402', 'Mary', 'Kimani', '+254712345602', 'mary.kimani@example.com', '45 River Road'),
    ('44444444-4444-4444-4444-444444444403', 'Chidi', 'Okafor', '+254712345603', 'chidi.okafor@example.com', '88 Palm Avenue'),
    ('44444444-4444-4444-4444-444444444404', 'Anita', 'Patel', '+254712345604', 'anita.patel@example.com', '23 Garden Lane')
ON CONFLICT (id) DO NOTHING;

-- Sample Classes (each assigned to a teacher)
INSERT INTO public.school_classes (id, class_name, teacher_id) VALUES
    ('22222222-2222-2222-2222-222222222201', 'Senior One', '11111111-1111-1111-1111-111111111101'),
    ('22222222-2222-2222-2222-222222222202', 'Senior Two', '11111111-1111-1111-1111-111111111102'),
    ('22222222-2222-2222-2222-222222222203', 'Senior Three', '11111111-1111-1111-1111-111111111103')
ON CONFLICT (id) DO NOTHING;

-- Sample Students (two assigned to each class, and each linked to a parent)
INSERT INTO public.students (id, first_name, last_name, admission_number, class_id, parent_id) VALUES
    ('33333333-3333-3333-3333-333333333301', 'Alice', 'Walker', 'ADM-1001', '22222222-2222-2222-2222-222222222201', '44444444-4444-4444-4444-444444444401'),
    ('33333333-3333-3333-3333-333333333302', 'David', 'Kimani', 'ADM-1002', '22222222-2222-2222-2222-222222222201', '44444444-4444-4444-4444-444444444402'),
    ('33333333-3333-3333-3333-333333333303', 'Grace', 'Okafor', 'ADM-1003', '22222222-2222-2222-2222-222222222202', '44444444-4444-4444-4444-444444444403'),
    ('33333333-3333-3333-3333-333333333304', 'Daniel', 'Patel', 'ADM-1004', '22222222-2222-2222-2222-222222222202', '44444444-4444-4444-4444-444444444404'),
    ('33333333-3333-3333-3333-333333333305', 'Sophia', 'Walker', 'ADM-1005', '22222222-2222-2222-2222-222222222203', '44444444-4444-4444-4444-444444444401'),
    ('33333333-3333-3333-3333-333333333306', 'Liam', 'Kimani', 'ADM-1006', '22222222-2222-2222-2222-222222222203', '44444444-4444-4444-4444-444444444402')
ON CONFLICT (id) DO NOTHING;

-- ----------------------------------------------------------------------------
-- 7. SAMPLE JOIN QUERY
-- Joins students, school_classes, teachers, and parents to show each student's
-- class, responsible teacher, and parent/guardian contact details.
-- ----------------------------------------------------------------------------
SELECT
    s.admission_number,
    s.first_name || ' ' || s.last_name AS student_name,
    c.class_name,
    t.first_name || ' ' || t.last_name AS teacher_name,
    p.first_name || ' ' || p.last_name AS parent_name,
    p.phone_number AS parent_phone
FROM public.students s
LEFT JOIN public.school_classes c ON s.class_id = c.id
LEFT JOIN public.teachers t ON c.teacher_id = t.id
LEFT JOIN public.parents p ON s.parent_id = p.id
ORDER BY c.class_name, s.last_name;
