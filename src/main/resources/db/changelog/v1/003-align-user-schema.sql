--liquibase formatted sql

--changeset vlad:003-align-user-schema
-- 1. Разрешаем NULL для имени и фамилии (заполняются позже в профиле)
ALTER TABLE public.users ALTER COLUMN first_name DROP NOT NULL;
ALTER TABLE public.users ALTER COLUMN second_name DROP NOT NULL;

-- 2. Обновляем существующих пользователей с CAREGIVER на OBSERVER (если есть)
UPDATE public.users SET role = 'OBSERVER' WHERE role = 'CAREGIVER';

-- 3. Обновляем ограничение CHECK для новой роли OBSERVER
ALTER TABLE public.users DROP CONSTRAINT chk_user_role;
ALTER TABLE public.users ADD CONSTRAINT chk_user_role CHECK (role IN ('PATIENT', 'OBSERVER'));
