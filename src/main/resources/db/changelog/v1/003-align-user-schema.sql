--liquibase formatted sql

--changeset vlad:003-align-user-schema
ALTER TABLE public.users ALTER COLUMN first_name DROP NOT NULL;
ALTER TABLE public.users ALTER COLUMN second_name DROP NOT NULL;

UPDATE public.users SET role = 'OBSERVER' WHERE role = 'CAREGIVER';

ALTER TABLE public.users DROP CONSTRAINT chk_user_role;
ALTER TABLE public.users ADD CONSTRAINT chk_user_role CHECK (role IN ('PATIENT', 'OBSERVER'));
