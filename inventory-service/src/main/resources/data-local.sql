MERGE INTO stock_item AS stock
USING (VALUES
    ('BOOK-1', 10),
    ('KEYBOARD-1', 5),
    ('STICKER-1', 0)
) AS initial_stock(product_id, available_quantity)
ON stock.product_id = initial_stock.product_id
WHEN NOT MATCHED THEN
    INSERT (product_id, available_quantity)
    VALUES (initial_stock.product_id, initial_stock.available_quantity);
