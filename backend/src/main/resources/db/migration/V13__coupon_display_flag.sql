-- Add display_on_storefront flag to coupons for storefront coupon showcase
ALTER TABLE coupons
  ADD COLUMN display_on_storefront BOOLEAN NOT NULL DEFAULT FALSE;
