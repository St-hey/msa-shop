INSERT INTO orderdb.orders (id, member_id, product_id, quantity, created_at)
SELECT id, member_id, product_id, quantity, created_at FROM shopdb.orders;
