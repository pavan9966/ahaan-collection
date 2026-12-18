ALTER TABLE orders
    ADD COLUMN loyalty_points_earned INT NOT NULL DEFAULT 0,
    ADD COLUMN loyalty_points_credited BOOLEAN NOT NULL DEFAULT FALSE;
