ALTER TABLE item ADD COLUMN pick_policy VARCHAR(10) NOT NULL DEFAULT 'FIFO';

UPDATE item SET pick_policy = 'FEFO', updated_at = now() WHERE code IN ('RAW-RESIN', 'RAW-DISPERSANT');
