DELETE FROM cart_items WHERE cart_id IN (SELECT id FROM carts WHERE user_id IN (SELECT id FROM users WHERE role <> 'CUSTOMER'));
DELETE FROM carts WHERE user_id IN (SELECT id FROM users WHERE role <> 'CUSTOMER');
DELETE FROM wishlists WHERE user_id IN (SELECT id FROM users WHERE role <> 'CUSTOMER');
DELETE FROM addresses WHERE user_id IN (SELECT id FROM users WHERE role <> 'CUSTOMER');
DELETE FROM stitching_measurements WHERE user_id IN (SELECT id FROM users WHERE role <> 'CUSTOMER');
