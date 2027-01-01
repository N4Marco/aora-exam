CREATE TABLE schools (
    id UUID PRIMARY KEY,
    slug VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    logo_asset_id UUID NULL,
    announcement TEXT,
    CONSTRAINT uq_schools_slug UNIQUE (slug)
);
