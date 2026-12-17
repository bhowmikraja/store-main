CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_customer_name_trgm
    ON customer USING gin (name gin_trgm_ops);

CREATE INDEX IF NOT EXISTS idx_order_customer_id
    ON "order" (customer_id);
