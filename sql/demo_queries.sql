SELECT id, name, capital, continent FROM countries ORDER BY name;

SELECT c.name, v.visa_type, v.validity_days, v.fee_usd FROM countries c JOIN visas v ON c.id = v.country_id ORDER BY c.name;

SELECT country_id, COUNT(*) AS visa_count FROM visas GROUP BY country_id;

SELECT * FROM visas WHERE fee_usd <= 40 ORDER BY fee_usd;

SELECT status, COUNT(*) AS application_count FROM web_visa_applications GROUP BY status;

SELECT t.name, COUNT(c.id) AS countries, MIN(v.fee_usd) AS min_fee
FROM visa_types t JOIN visas v ON t.name = v.visa_type
JOIN countries c ON c.id = v.country_id
GROUP BY t.name ORDER BY countries DESC;
