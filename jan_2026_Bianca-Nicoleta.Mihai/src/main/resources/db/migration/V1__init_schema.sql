-- Initial tables for: Geography (country/county/city), Clients, Buildings

-- Geography
CREATE TABLE IF NOT EXISTS country
(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS county
(
    id BIGSERIAL PRIMARY KEY,
    country_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    CONSTRAINT fk_county_country FOREIGN KEY
            (country_id) REFERENCES country
            (id) ON DELETE RESTRICT,
    CONSTRAINT uq_county_country_name UNIQUE(country_id,name)
);

CREATE INDEX IF NOT EXISTS idx_county_country_id ON county (country_id);

CREATE TABLE IF NOT EXISTS city
(
    id BIGSERIAL PRIMARY KEY,
    county_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    CONSTRAINT fk_city_county FOREIGN KEY (county_id) REFERENCES county (id) ON DELETE RESTRICT,
    CONSTRAINT uq_city_county_name UNIQUE(county_id,name)
);

CREATE INDEX IF NOT EXISTS idx_city_county_id ON city (county_id);

-- Clients
CREATE TABLE IF NOT EXISTS client
(
    id BIGSERIAL PRIMARY KEY,
    client_type VARCHAR(20)  NOT NULL,
    name         VARCHAR(200) NOT NULL,
    identifier   VARCHAR(30)  NOT NULL,
    email        VARCHAR(200),
    phone        VARCHAR(50),
    address_line VARCHAR(255),
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_client_identifier UNIQUE(identifier)
);

CREATE INDEX IF NOT EXISTS idx_client_name ON client (name);

-- Buildings
CREATE TABLE IF NOT EXISTS building
(
    id BIGSERIAL PRIMARY KEY,
    owner_client_id BIGINT NOT NULL,
    city_id BIGINT NOT NULL,
    street VARCHAR(200) NOT NULL,
    number            VARCHAR(50)  NOT NULL,
    construction_year INT,
    building_type     VARCHAR(30)  NOT NULL,
    floors            INT          NOT NULL DEFAULT 0,
    surface_area      NUMERIC(12,2)       NOT NULL,
    insured_value     NUMERIC(15,2)       NOT NULL,
    flood_zone        BOOLEAN,
    earthquake_zone   BOOLEAN,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_building_owner FOREIGN KEY
    (owner_client_id) REFERENCES client
    (id) ON DELETE RESTRICT,
    CONSTRAINT fk_building_city FOREIGN KEY
    (city_id) REFERENCES city
    (id) ON DELETE RESTRICT,
    CONSTRAINT chk_building_surface_area_positive CHECK
    (surface_area > 0),
    CONSTRAINT chk_building_insured_value_positive CHECK
    (insured_value > 0),
    CONSTRAINT chk_building_floors_non_negative CHECK
    (floors>=0)
);

CREATE INDEX IF NOT EXISTS idx_building_owner_client_id ON building (owner_client_id);
CREATE INDEX IF NOT EXISTS idx_building_city_id ON building (city_id);
