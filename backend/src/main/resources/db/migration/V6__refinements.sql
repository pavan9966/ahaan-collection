-- Add express fee, loyalty/store credit usage, and cancelled_by tracking on orders
ALTER TABLE orders ADD COLUMN express_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE orders ADD COLUMN loyalty_points_used INT NOT NULL DEFAULT 0;
ALTER TABLE orders ADD COLUMN loyalty_discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE orders ADD COLUMN store_credit_used DECIMAL(10,2) NOT NULL DEFAULT 0.00;
ALTER TABLE orders ADD COLUMN cancelled_by VARCHAR(30) NULL;
