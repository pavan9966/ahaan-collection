-- Track exact delivery timestamp for strict 7-day return window
ALTER TABLE orders ADD COLUMN delivered_at DATETIME NULL;

-- Ensure Return Policy static page reflects the 7-day post-delivery window
UPDATE banner_pages
SET content = 'Ahaan Collection offers a 7-day return window from the date of delivery for unused items with original tags and packaging intact. Custom-stitched blouses/dresses, fall & pico altered sarees, and final-sale items are non-returnable. Once the returned item passes quality inspection, refunds are initiated to the original payment method (or store credit) within 5 working days.'
WHERE slug = 'return-policy';
