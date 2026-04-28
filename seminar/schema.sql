-- ============================================================
-- schema.sql  — спутниковая система
-- Запускается вручную один раз: psql -f schema.sql
-- ============================================================

-- ---- Группировки спутников ----
CREATE TABLE IF NOT EXISTS satellite_constellation (
    id   BIGSERIAL    PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

-- Индекс на name — часто используется для поиска группировки по имени
-- (данные группировок добавляются редко, поэтому индекс оправдан)
CREATE INDEX IF NOT EXISTS idx_constellation_name ON satellite_constellation(name);

-- ---- Система управления энергией ----
-- Выносим в отдельную таблицу (@OneToOne), потому что:
--   • EnergySystem может понадобиться независимый доступ (мониторинг энергии)
--   • Нормализация: данные питания логически отделены от данных спутника
--   • Снижает ширину строки основной таблицы satellite
CREATE TABLE IF NOT EXISTS energy_system (
     id                   BIGSERIAL PRIMARY KEY,
     battery_level        DOUBLE PRECISION NOT NULL,
     low_battery_threshold DOUBLE PRECISION NOT NULL,
     max_battery          DOUBLE PRECISION NOT NULL,
     min_battery          DOUBLE PRECISION NOT NULL
);

-- ---- Базовая таблица спутников (стратегия JOINED) ----
CREATE TABLE IF NOT EXISTS satellite (
    id                    BIGSERIAL    PRIMARY KEY,
    satellite_type        VARCHAR(50)  NOT NULL,   -- дискриминатор: IMAGING / COMMUNICATION
    name                  VARCHAR(255) NOT NULL,
    constellation_id      BIGINT       REFERENCES satellite_constellation(id) ON DELETE CASCADE,
    energy_system_id      BIGINT       UNIQUE REFERENCES energy_system(id) ON DELETE CASCADE
);

-- Индекс на constellation_id — JOIN-ы при загрузке группировки будут частыми
CREATE INDEX IF NOT EXISTS idx_satellite_constellation ON satellite(constellation_id);

-- ---- Состояние спутника (@Embedded — НЕ отдельная таблица) ----
-- SatelliteState встраивается прямо в satellite, потому что:
--   • Не может существовать без спутника (нет самостоятельного смысла)
--   • Отдельный доступ к состоянию не нужен
--   • Данные маленькие (2 колонки) — не раздувают таблицу критично
ALTER TABLE satellite
    ADD COLUMN IF NOT EXISTS state_is_active    BOOLEAN      NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS state_status_msg   VARCHAR(255) NOT NULL DEFAULT 'Не активирован';

-- ---- Спутники ДЗЗ (дочерняя таблица, стратегия JOINED) ----
CREATE TABLE IF NOT EXISTS imaging_satellite (
    id           BIGINT PRIMARY KEY REFERENCES satellite(id) ON DELETE CASCADE,
    resolution   DOUBLE PRECISION NOT NULL,
    photos_taken INT              NOT NULL DEFAULT 0
);

-- ---- Спутники связи (дочерняя таблица, стратегия JOINED) ----
CREATE TABLE IF NOT EXISTS communication_satellite (
    id        BIGINT PRIMARY KEY REFERENCES satellite(id) ON DELETE CASCADE,
    bandwidth DOUBLE PRECISION NOT NULL
);