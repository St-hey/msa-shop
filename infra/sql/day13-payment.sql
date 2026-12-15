CREATE DATABASE IF NOT EXISTS paymentdb;
CREATE USER IF NOT EXISTS 'payments'@'%' IDENTIFIED BY 'payments1234';
GRANT ALL ON paymentdb.* TO 'payments'@'%';

CREATE TABLE IF NOT EXISTS paymentdb.payments (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    order_id   VARCHAR(36) NOT NULL,
    amount     INT         NOT NULL,
    status     VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_payments_order (order_id)
);
