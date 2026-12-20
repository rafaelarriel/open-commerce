CREATE SEQUENCE item_suppliers_id_seq START WITH 1 INCREMENT BY 1;
CREATE TABLE item_suppliers (
    id BIGINT PRIMARY KEY,
    item_id BIGINT NOT NULL REFERENCES items(id),
    supplier_id BIGINT NOT NULL REFERENCES partners(id),
    supplier_sku VARCHAR(255),
    purchase_price DECIMAL(19,2) CHECK (purchase_price >= 0),
    preferred BOOLEAN NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT item_supplier_unique UNIQUE (item_id, supplier_id),
    CONSTRAINT item_supplier_preferred_active CHECK (NOT preferred OR active)
);
CREATE INDEX item_suppliers_item_idx ON item_suppliers(item_id);
CREATE INDEX item_suppliers_supplier_idx ON item_suppliers(supplier_id);
