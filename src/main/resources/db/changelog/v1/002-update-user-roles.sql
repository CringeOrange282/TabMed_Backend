--liquibase formatted sql

--changeset vlad:002-update-user-roles
ALTER TABLE public.users DROP CONSTRAINT chk_user_role;

ALTER TABLE public.users ADD CONSTRAINT chk_user_role CHECK (role IN ('PATIENT', 'CAREGIVER'));
