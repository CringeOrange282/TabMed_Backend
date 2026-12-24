--liquibase formatted sql

--changeset vlad:001-seed-dev-data context:dev

-- Тестовые пользователи (пароль для обоих: 123456)
INSERT INTO public.users (first_name, second_name, email, password, emergency_contact, role)
VALUES
    ('Иван', 'Иванов', 'patient@tabmed.ru', '$2a$10$rxSjJQm7A60WtlY/pMLPhe0vZw9RVNJqEIWjLYgX2wibHEOlfN1zu', '+79991112233', 'PATIENT'),
    ('Анна', 'Петрова', 'observer@tabmed.ru', '$2a$10$rxSjJQm7A60WtlY/pMLPhe0vZw9RVNJqEIWjLYgX2wibHEOlfN1zu', NULL, 'OBSERVER')
ON CONFLICT (email) DO NOTHING;

-- Базовый справочник лекарств
INSERT INTO public.medications (name, manufacturer, tablet_form)
VALUES
    ('Парацетамол', 'Фармстандарт', 'Таблетки 500 мг'),
    ('Ибупрофен', 'Хемофарм', 'Таблетки 400 мг'),
    ('Амоксициллин', 'Синтез', 'Капсулы 500 мг'),
    ('Витамин D3', 'Эвалар', 'Капли 10 мл')
ON CONFLICT ON CONSTRAINT uq_medication_full DO NOTHING;
