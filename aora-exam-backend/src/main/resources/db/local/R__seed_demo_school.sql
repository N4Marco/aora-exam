INSERT INTO schools (id, slug, name, logo_asset_id, announcement)
VALUES (
    '950e8a98-191d-434f-91f3-b58f83c3f110',
    'truong-demo',
    'Trường THPT Demo',
    NULL,
    'Chào mừng thầy cô và học sinh đến với Aora Exam.'
)
ON CONFLICT (slug) DO NOTHING;
