CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id UUID NOT NULL,
    sku VARCHAR(64) NOT NULL,
    name VARCHAR(255) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    min_stock NUMERIC(15, 3) NOT NULL DEFAULT 0 CHECK (min_stock >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    -- Aynı kiracıda SKU tekrar edemez; farklı kiracılar aynı SKU'yu kullanabilir.
    -- Bu kısıtın index'i tenant_id ile başladığı için kiracı filtresini de hızlandırır.
    CONSTRAINT uq_products_tenant_sku UNIQUE (tenant_id, sku)
);
