MERGE INTO visa_types(name) KEY(name) VALUES ('Tourist Visa'),('Business Visa'),('Student Visa'),('Transit Visa'),('Work Visa'),('Visitor Visa'),('Schengen Visa'),('Standard Visa');
INSERT INTO countries (id, name, capital, continent) SELECT 'C001', 'Japan', 'Tokyo', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C001');
INSERT INTO countries (id, name, capital, continent) SELECT 'C002', 'Germany', 'Berlin', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C002');
INSERT INTO countries (id, name, capital, continent) SELECT 'C003', 'Kazakhstan', 'Astana', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C003');
INSERT INTO visas (country_id, visa_type, validity_days, fee_usd) SELECT 'C001', 'Tourist Visa', 90, 30.0 WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM visas WHERE country_id = 'C001' AND visa_type = 'Tourist Visa');
INSERT INTO visas (country_id, visa_type, validity_days, fee_usd) SELECT 'C002', 'Schengen Visa', 90, 80.0 WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM visas WHERE country_id = 'C002' AND visa_type = 'Schengen Visa');
INSERT INTO visas (country_id, visa_type, validity_days, fee_usd) SELECT 'C003', 'Standard Visa', 30, 20.0 WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded') AND NOT EXISTS (SELECT 1 FROM visas WHERE country_id = 'C003' AND visa_type = 'Standard Visa');
INSERT INTO app_settings (setting_key, setting_value) SELECT 'demo_seeded', 'true' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'demo_seeded');

INSERT INTO countries (id, name, capital, continent) SELECT 'C101', 'United States', 'Washington, D.C.', 'North America' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C101' OR LOWER(name) = LOWER('United States'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C102', 'Canada', 'Ottawa', 'North America' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C102' OR LOWER(name) = LOWER('Canada'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C103', 'United Kingdom', 'London', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C103' OR LOWER(name) = LOWER('United Kingdom'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C104', 'Australia', 'Canberra', 'Oceania' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C104' OR LOWER(name) = LOWER('Australia'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C105', 'Singapore', 'Singapore', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C105' OR LOWER(name) = LOWER('Singapore'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C106', 'South Korea', 'Seoul', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C106' OR LOWER(name) = LOWER('South Korea'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C107', 'United Arab Emirates', 'Abu Dhabi', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C107' OR LOWER(name) = LOWER('United Arab Emirates'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C108', 'Turkey', 'Ankara', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C108' OR LOWER(name) = LOWER('Turkey'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C109', 'France', 'Paris', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C109' OR LOWER(name) = LOWER('France'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C110', 'Italy', 'Rome', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C110' OR LOWER(name) = LOWER('Italy'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C111', 'Spain', 'Madrid', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C111' OR LOWER(name) = LOWER('Spain'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C112', 'Netherlands', 'Amsterdam', 'Europe' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C112' OR LOWER(name) = LOWER('Netherlands'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C113', 'China', 'Beijing', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C113' OR LOWER(name) = LOWER('China'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C114', 'India', 'New Delhi', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C114' OR LOWER(name) = LOWER('India'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C115', 'Malaysia', 'Kuala Lumpur', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C115' OR LOWER(name) = LOWER('Malaysia'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C116', 'Thailand', 'Bangkok', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C116' OR LOWER(name) = LOWER('Thailand'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C117', 'Uzbekistan', 'Tashkent', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C117' OR LOWER(name) = LOWER('Uzbekistan'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C118', 'Kyrgyzstan', 'Bishkek', 'Asia' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C118' OR LOWER(name) = LOWER('Kyrgyzstan'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C119', 'Brazil', 'Brasilia', 'South America' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C119' OR LOWER(name) = LOWER('Brazil'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C120', 'Egypt', 'Cairo', 'Africa' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C120' OR LOWER(name) = LOWER('Egypt'));
INSERT INTO countries (id, name, capital, continent) SELECT 'C121', 'New Zealand', 'Wellington', 'Oceania' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2') AND NOT EXISTS (SELECT 1 FROM countries WHERE id = 'C121' OR LOWER(name) = LOWER('New Zealand'));

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Tourist Visa', 90, 30.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Tourist Visa');

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Student Visa', 365, 75.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Student Visa');

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Work Visa', 365, 120.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Work Visa');

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Business Visa', 90, 65.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Business Visa');

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Transit Visa', 7, 15.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Transit Visa');

INSERT INTO visas (country_id, visa_type, validity_days, fee_usd)
SELECT c.id, 'Visitor Visa', 60, 40.0 FROM countries c
WHERE LOWER(c.name) IN ('japan', 'germany', 'kazakhstan', 'united states', 'canada', 'united kingdom', 'australia', 'singapore', 'south korea', 'united arab emirates', 'turkey', 'france', 'italy', 'spain', 'netherlands', 'china', 'india', 'malaysia', 'thailand', 'uzbekistan', 'kyrgyzstan', 'brazil', 'egypt', 'new zealand')
AND NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2')
AND NOT EXISTS (SELECT 1 FROM visas v WHERE v.country_id = c.id AND v.visa_type = 'Visitor Visa');

INSERT INTO app_settings (setting_key, setting_value) SELECT 'portal_catalog_v2', 'true' WHERE NOT EXISTS (SELECT 1 FROM app_settings WHERE setting_key = 'portal_catalog_v2');
