MERGE INTO customer_orders AS orders
USING (VALUES
    (UUID '00000000-0000-4000-8000-000000000001', 'STICKER-1', 1, 'REJECTED')
) AS sample(id, product_id, quantity, status)
ON orders.id = sample.id
WHEN NOT MATCHED THEN
    INSERT (id, product_id, quantity, status, created_at)
    VALUES (sample.id, sample.product_id, sample.quantity, sample.status, CURRENT_TIMESTAMP);
