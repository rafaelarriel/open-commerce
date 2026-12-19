CREATE SEQUENCE attributes_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE attribute_options_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE item_attributes_id_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE item_attribute_options_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE attributes (
    id BIGINT PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(255) NOT NULL,
    description VARCHAR(2000), kind VARCHAR(32) NOT NULL,
    active BOOLEAN NOT NULL, created_at TIMESTAMP WITH TIME ZONE NOT NULL, updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT attribute_kind_check CHECK (kind IN ('TEXT','INTEGER','DECIMAL','BOOLEAN','DATE','DATETIME','SELECT','MULTI_SELECT'))
);
CREATE TABLE attribute_options (
    id BIGINT PRIMARY KEY, attribute_id BIGINT NOT NULL REFERENCES attributes(id), label VARCHAR(255) NOT NULL,
    option_value VARCHAR(255) NOT NULL, sort_position INTEGER NOT NULL, active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL, updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT option_value_unique UNIQUE (attribute_id, option_value), CONSTRAINT option_id_attribute_unique UNIQUE (id, attribute_id)
);
CREATE TABLE item_attributes (
    id BIGINT PRIMARY KEY, item_id BIGINT NOT NULL REFERENCES items(id), attribute_id BIGINT NOT NULL REFERENCES attributes(id),
    text_value VARCHAR(2000), integer_value BIGINT, decimal_value DECIMAL(19,6), boolean_value BOOLEAN,
    date_value DATE, date_time_value TIMESTAMP, created_at TIMESTAMP WITH TIME ZONE NOT NULL, updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT item_attribute_unique UNIQUE (item_id, attribute_id), CONSTRAINT assignment_id_attribute_unique UNIQUE (id, attribute_id)
);
CREATE TABLE item_attribute_options (
    id BIGINT PRIMARY KEY, item_attribute_id BIGINT NOT NULL, attribute_option_id BIGINT NOT NULL, attribute_id BIGINT NOT NULL,
    CONSTRAINT assignment_option_unique UNIQUE (item_attribute_id, attribute_option_id),
    CONSTRAINT assignment_option_assignment_fk FOREIGN KEY (item_attribute_id, attribute_id) REFERENCES item_attributes(id, attribute_id),
    CONSTRAINT assignment_option_option_fk FOREIGN KEY (attribute_option_id, attribute_id) REFERENCES attribute_options(id, attribute_id)
);
CREATE INDEX attribute_options_attribute_idx ON attribute_options(attribute_id);
CREATE INDEX item_attributes_attribute_idx ON item_attributes(attribute_id, item_id);
CREATE INDEX item_attribute_options_option_idx ON item_attribute_options(attribute_option_id);
