CREATE SEQUENCE units_of_measure_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE items_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE items_code_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE units_of_measure (
    id BIGINT PRIMARY KEY,
    code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    allows_fraction BOOLEAN NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE items (
    id BIGINT PRIMARY KEY,
    code BIGINT NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    sku VARCHAR(255) UNIQUE,
    barcode VARCHAR(255) UNIQUE,
    kind VARCHAR(32) NOT NULL CHECK (kind IN ('PRODUCT', 'SERVICE')),
    manufacturer_id BIGINT REFERENCES partners(id),
    unit_of_measure_id BIGINT NOT NULL REFERENCES units_of_measure(id),
    sale_price DECIMAL(19, 2) CHECK (sale_price >= 0),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX items_manufacturer_idx ON items(manufacturer_id);
CREATE INDEX items_unit_idx ON items(unit_of_measure_id);
CREATE INDEX items_name_idx ON items(name);

INSERT INTO units_of_measure (id, code, name, allows_fraction, active, created_at, updated_at) VALUES
 (nextval('units_of_measure_id_seq'), 'UN', 'Unit', false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'KG', 'Kilogram', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'G', 'Gram', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'L', 'Liter', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'ML', 'Milliliter', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'M', 'Meter', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'CM', 'Centimeter', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'CX', 'Box', false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'PAR', 'Pair', false, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
 (nextval('units_of_measure_id_seq'), 'H', 'Hour', true, true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
