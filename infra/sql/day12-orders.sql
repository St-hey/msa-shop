USE orderdb;

RENAME TABLE orders TO orders_day11;

CREATE TABLE orders (
    order_id   VARCHAR(36)  NOT NULL,
    member_id  BIGINT       NOT NULL,
    product_id BIGINT       NOT NULL,
    price      INT          NOT NULL,
    quantity   INT          NOT NULL,
    status     VARCHAR(20)  NOT NULL,
    created_at DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (order_id),
    KEY idx_orders_member (member_id)
);
