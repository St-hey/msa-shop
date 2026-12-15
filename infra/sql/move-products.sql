CREATE DATABASE IF NOT EXISTS productdb;
CREATE USER IF NOT EXISTS 'products'@'%' IDENTIFIED BY 'products1234';
GRANT ALL ON productdb.* TO 'products'@'%';

CREATE TABLE IF NOT EXISTS productdb.products LIKE shopdb.products;
INSERT IGNORE INTO productdb.products SELECT * FROM shopdb.products;

SELECT COUNT(*) AS moved_products FROM productdb.products;
