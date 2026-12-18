-- Seed HAPPY40 and BIGBOGO as active storefront showcase coupons without duplicating existing rows
INSERT INTO coupons (
  code, description, discount_type, discount_value, max_discount_amount,
  min_order_value, buy_x_qty, get_y_qty, stackable, usage_limit,
  valid_from, valid_until, active, display_on_storefront
)
SELECT
  'HAPPY40', 'Flat 40% off sitewide', 'PERCENTAGE', 40.00, NULL,
  0.00, NULL, NULL, FALSE, 1000,
  '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE, TRUE
WHERE NOT EXISTS (SELECT 1 FROM coupons WHERE code = 'HAPPY40');

INSERT INTO coupons (
  code, description, discount_type, discount_value, max_discount_amount,
  min_order_value, buy_x_qty, get_y_qty, stackable, usage_limit,
  valid_from, valid_until, active, display_on_storefront
)
SELECT
  'BIGBOGO', 'Buy 1 Get 1 Free sitewide', 'BUY_X_GET_Y', 0.00, NULL,
  0.00, 1, 1, FALSE, 1000,
  '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE, TRUE
WHERE NOT EXISTS (SELECT 1 FROM coupons WHERE code = 'BIGBOGO');
