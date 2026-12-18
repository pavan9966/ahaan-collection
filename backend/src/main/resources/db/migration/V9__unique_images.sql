-- Assign unique local images to every category, product media row, hero banner, and journal post
UPDATE categories SET image_url = '/images/categories/cat-sarees.jpg' WHERE id = 1;
UPDATE categories SET image_url = '/images/categories/cat-dresses.jpg' WHERE id = 2;

UPDATE product_media SET url = '/images/products/p1-kanjeevaram-front.jpg' WHERE product_id = 1 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p1-kanjeevaram-pallu.jpg' WHERE product_id = 1 AND sort_order = 2;
UPDATE product_media SET url = '/images/products/p2-banarasi-emerald.jpg'   WHERE product_id = 2 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p3-cotton-ivory.jpg'       WHERE product_id = 3 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p4-georgette-blush.jpg'    WHERE product_id = 4 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p5-chiffon-sapphire.jpg'   WHERE product_id = 5 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p6-anarkali-champagne.jpg' WHERE product_id = 6 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p7-kurti-indigo.jpg'       WHERE product_id = 7 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p8-gown-wine.jpg'          WHERE product_id = 8 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p9-western-sage.jpg'       WHERE product_id = 9 AND sort_order = 1;
UPDATE product_media SET url = '/images/products/p10-predraped-ruby.jpg'    WHERE product_id = 10 AND sort_order = 1;

UPDATE banner_pages SET image_url = '/images/banners/hero-bridal.jpg'       WHERE slug = 'hero-bridal';
UPDATE banner_pages SET image_url = '/images/banners/hero-dresses.jpg'      WHERE slug = 'hero-dresses';
UPDATE banner_pages SET image_url = '/images/banners/journal-silk-care.jpg' WHERE slug = 'blog-silk-care';
