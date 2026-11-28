ALTER TABLE IF EXISTS transaction_categories
    ADD COLUMN IF NOT EXISTS budget numeric(19, 2);