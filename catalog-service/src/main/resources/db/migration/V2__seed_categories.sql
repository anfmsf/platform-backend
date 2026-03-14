INSERT INTO catalog_service.categories (id, code, name, description) VALUES
(gen_random_uuid(), 'ELECTRICIAN', 'Electrician', 'Electrical repairs and installations'),
(gen_random_uuid(), 'PLUMBING', 'Plumbing', 'Plumbing and water supply'),
(gen_random_uuid(), 'CLEANING', 'Cleaning', 'Home and office cleaning'),
(gen_random_uuid(), 'CONSTRUCTION', 'Construction', 'Construction and house building'),
(gen_random_uuid(), 'LABOUR', 'Labour', 'General labour and moving')
ON CONFLICT (code) DO NOTHING;
