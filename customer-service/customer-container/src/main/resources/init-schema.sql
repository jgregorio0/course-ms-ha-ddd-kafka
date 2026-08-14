DROP SCHEMA IF EXISTS "customer" CASCADE;

CREATE SCHEMA customer;

CREATE
EXTENSION IF NOT EXISTS "uuid-ossp";

DROP TABLE IF EXISTS customer.customers CASCADE;

CREATE TABLE customer.customers
(
    id         uuid NOT NULL,
    username   character varying COLLATE pg_catalog."default",
    first_name character varying COLLATE pg_catalog."default",
    last_name  character varying COLLATE pg_catalog."default",
    CONSTRAINT customers_pkey PRIMARY KEY (id)
);

DROP
MATERIALIZED VIEW IF EXISTS customer.order_customer_m_view;

CREATE
MATERIALIZED VIEW customer.order_customer_m_view
TABLESPACE pg_default
AS
SELECT id,
       username,
       first_name,
       last_name
FROM customer.customers WITH DATA;

REFRESH MATERIALIZED VIEW customer.order_customer_m_view;

CREATE OR REPLACE
FUNCTION customer.refresh_order_customer_m_view()
returns TRIGGER
AS
'
BEGIN
    REFRESH MATERIALIZED VIEW customer.order_customer_m_view;
    return null;
END;
' LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS refresh_order_customer_m_view_trigger ON customer.customers;

CREATE TRIGGER refresh_order_customer_m_view_trigger
    after INSERT OR UPDATE OR DELETE OR TRUNCATE
    ON customer.customers FOR EACH STATEMENT
    EXECUTE PROCEDURE customer.refresh_order_customer_m_view();
