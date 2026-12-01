INSERT INTO item (code, name, type, unit, lot_size)
VALUES ('RAW-RESIN', '플라스틱 원료', 'RAW', 'g', NULL),
       ('RAW-TERMINAL', '금속 단자', 'RAW', '개', NULL),
       ('FG-HOUSING-A', '커넥터 하우징 A', 'PRODUCT', '개', 500),
       ('FG-HOUSING-B', '커넥터 하우징 B', 'PRODUCT', '개', 400);

INSERT INTO stock (item_id, quantity, safety_quantity)
SELECT id,
       0,
       CASE code WHEN 'RAW-RESIN' THEN 3000 WHEN 'RAW-TERMINAL' THEN 600 ELSE 0 END
FROM item;
