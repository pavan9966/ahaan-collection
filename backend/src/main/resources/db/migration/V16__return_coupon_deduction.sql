ALTER TABLE return_refunds
    ADD COLUMN gross_amount DECIMAL(12,2) NULL,
    ADD COLUMN coupon_deduction DECIMAL(12,2) NULL;
