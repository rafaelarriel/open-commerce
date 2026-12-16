CREATE SEQUENCE contacts_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE partners_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE partners_code_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE contacts (
    id BIGINT PRIMARY KEY,
    email VARCHAR(255),
    phone VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT contacts_has_value CHECK (email IS NOT NULL OR phone IS NOT NULL)
);

CREATE TABLE partners (
    id BIGINT PRIMARY KEY,
    code BIGINT NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    trade_name VARCHAR(255),
    person_type VARCHAR(32) NOT NULL,
    document VARCHAR(255),
    contact_id BIGINT UNIQUE,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT partners_contact_fk FOREIGN KEY (contact_id) REFERENCES contacts(id),
    CONSTRAINT partners_person_type_check CHECK (person_type IN ('INDIVIDUAL', 'LEGAL_ENTITY'))
);

CREATE TABLE partner_kinds (
    partner_id BIGINT NOT NULL REFERENCES partners(id),
    kind VARCHAR(32) NOT NULL,
    PRIMARY KEY (partner_id, kind),
    CONSTRAINT partner_kind_check CHECK (kind IN ('BUYER', 'SUPPLIER', 'MANUFACTURER'))
);
