CREATE TABLE customers (
    id UUID PRIMARY KEY,
    version BIGINT NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    phone_number VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    customer_status TEXT NOT NULL CHECK (customer_status IN ('ACTIVE', 'INACTIVE', 'DELETED')),
    preferred_time_zone VARCHAR(100) NOT NULL,
    language VARCHAR(100) NOT NULL,
    marketing_opt_in BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE UNIQUE INDEX uq_customers_email_not_deleted
    ON customers (email)
    WHERE customer_status <> 'DELETED';
CREATE UNIQUE INDEX uq_phone_number_not_deleted on customers (phone_number) WHERE customer_status <> 'DELETED';

CREATE TABLE addresses (
    address_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY ,
    customer_id UUID NOT NULL REFERENCES customers(id),
    address_line_1 VARCHAR(100) NOT NULL,
    address_line_2 VARCHAR(100),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(100) NOT NULL,
    country_code VARCHAR(2) NOT NULL,
    primary_indicator BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_addresses_customer_id ON addresses (customer_id);
CREATE UNIQUE INDEX uq_addresses_primary_per_customer ON addresses (customer_id) WHERE primary_indicator = TRUE;

CREATE TABLE customer_tags (
    customer_id UUID NOT NULL REFERENCES customers(id),
    tag TEXT NOT NULL,
    PRIMARY KEY (customer_id, tag)
);
