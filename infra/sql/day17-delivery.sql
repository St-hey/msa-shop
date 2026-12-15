CREATE DATABASE IF NOT EXISTS deliverydb;
CREATE USER IF NOT EXISTS 'deliveries'@'%' IDENTIFIED BY 'deliveries1234';
GRANT ALL ON deliverydb.* TO 'deliveries'@'%';
