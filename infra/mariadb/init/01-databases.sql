CREATE DATABASE shopdb;
CREATE USER 'shop'@'%' IDENTIFIED BY 'shop1234';
GRANT ALL ON shopdb.* TO 'shop'@'%';

CREATE DATABASE orderdb;
CREATE USER 'orders'@'%' IDENTIFIED BY 'orders1234';
GRANT ALL ON orderdb.* TO 'orders'@'%';

CREATE DATABASE productdb;
CREATE USER 'products'@'%' IDENTIFIED BY 'products1234';
GRANT ALL ON productdb.* TO 'products'@'%';

CREATE DATABASE memberdb;
CREATE USER 'members'@'%' IDENTIFIED BY 'members1234';
GRANT ALL ON memberdb.* TO 'members'@'%';

CREATE DATABASE paymentdb;
CREATE USER 'payments'@'%' IDENTIFIED BY 'payments1234';
GRANT ALL ON paymentdb.* TO 'payments'@'%';

CREATE DATABASE deliverydb;
CREATE USER 'deliveries'@'%' IDENTIFIED BY 'deliveries1234';
GRANT ALL ON deliverydb.* TO 'deliveries'@'%';
