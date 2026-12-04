ALTER TABLE lot ADD COLUMN work_order_number VARCHAR(30);

UPDATE lot l
SET work_order_number = w.order_number
FROM work_order w
WHERE w.id = l.work_order_id;

ALTER TABLE lot ALTER COLUMN work_order_number SET NOT NULL;

CREATE SEQUENCE material_lot_number_seq;

INSERT INTO material_lot (lot_number, item_id, quantity, remaining_quantity, received_at)
SELECT 'RM-INIT-' || lpad(i.id::text, 3, '0'), s.item_id, s.quantity, s.quantity, now()
FROM stock s
         JOIN item i ON i.id = s.item_id
WHERE i.type = 'RAW'
  AND s.quantity > 0;
