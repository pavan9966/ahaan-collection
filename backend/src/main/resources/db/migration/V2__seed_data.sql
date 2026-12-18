-- Seed Data for Ahaan Collection Saree & Dress E-Commerce
-- Password for all seeded accounts: "Ahaan Collection@2026" (BCrypt hash)

INSERT INTO users (name, email, phone, password_hash, role, status, email_verified, phone_verified, marketing_opt_in) VALUES
('Ananya Sharma (Owner)', 'owner@Ahaan Collectionboutique.in', '9845000001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'OWNER', 'ACTIVE', TRUE, TRUE, TRUE),
('Meera Nair (Catalogue)', 'catalogue@Ahaan Collectionboutique.in', '9845000002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CATALOGUE_MANAGER', 'ACTIVE', TRUE, TRUE, TRUE),
('Rohan Verma (Orders)', 'orders@Ahaan Collectionboutique.in', '9845000003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ORDER_STAFF', 'ACTIVE', TRUE, TRUE, TRUE),
('Kavya Rao (Marketing)', 'marketing@Ahaan Collectionboutique.in', '9845000004', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'MARKETING_MANAGER', 'ACTIVE', TRUE, TRUE, TRUE),
('Priya Menon', 'priya@example.com', '9845011111', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CUSTOMER', 'ACTIVE', TRUE, TRUE, TRUE);

INSERT INTO loyalty_accounts (user_id, points_balance, store_credit_balance, referral_code) VALUES
(5, 250, 150.00, 'PRIYA250');

INSERT INTO addresses (user_id, name, phone, line1, line2, city, state, pincode, type, is_default) VALUES
(5, 'Priya Menon', '9845011111', '14, Indiranagar 100 Feet Road', 'Near CMH Hospital', 'Bengaluru', 'Karnataka', '560038', 'SHIPPING', TRUE),
(5, 'Priya Menon', '9845011111', '14, Indiranagar 100 Feet Road', 'Near CMH Hospital', 'Bengaluru', 'Karnataka', '560038', 'BILLING', TRUE);

-- Top-level Categories
INSERT INTO categories (id, name, parent_id, slug, description, image_url, return_window_days, seo_title, seo_description, sort_order) VALUES
(1, 'Sarees', NULL, 'sarees', 'Handwoven and designer sarees across India', 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=800&q=80', 7, 'Buy Heritage & Designer Sarees Online | Ahaan Collection', 'Explore Banarasi, Kanjeevaram, Silk, Cotton & Designer Sarees.', 1),
(2, 'Dresses', NULL, 'dresses', 'Contemporary ethnic, party, casual and festive dresses', 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=800&q=80', 10, 'Buy Ethnic & Western Dresses Online | Ahaan Collection', 'Shop Kurtis, Gowns, Party, Casual & Ethnic Dresses.', 2);

-- Saree Sub-categories
INSERT INTO categories (id, name, parent_id, slug, description, return_window_days, sort_order) VALUES
(3, 'Silk Sarees', 1, 'silk-sarees', 'Pure mulberry and tussar silk sarees', 7, 1),
(4, 'Cotton Sarees', 1, 'cotton-sarees', 'Breathable handloom cotton sarees', 7, 2),
(5, 'Georgette Sarees', 1, 'georgette-sarees', 'Flowy georgette drapes for every occasion', 7, 3),
(6, 'Chiffon Sarees', 1, 'chiffon-sarees', 'Lightweight chiffon sarees', 7, 4),
(7, 'Banarasi Sarees', 1, 'banarasi-sarees', 'Authentic Varanasi zari brocade sarees', 5, 5),
(8, 'Kanjeevaram Sarees', 1, 'kanjeevaram-sarees', 'Bridal Kanchipuram silk sarees', 5, 6),
(9, 'Designer Sarees', 1, 'designer-sarees', 'Modern embroidered and cocktail sarees', 7, 7);

-- Dress Sub-categories
INSERT INTO categories (id, name, parent_id, slug, description, return_window_days, sort_order) VALUES
(10, 'Casual Dresses', 2, 'casual-dresses', 'Everyday comfort silhouettes', 10, 1),
(11, 'Party Dresses', 2, 'party-dresses', 'Statement evening and cocktail dresses', 10, 2),
(12, 'Ethnic Dresses', 2, 'ethnic-dresses', 'Anarkalis, festive maxis and Indo-western sets', 10, 3),
(13, 'Western Dresses', 2, 'western-dresses', 'Chic midi, wrap and A-line dresses', 10, 4),
(14, 'Kurtis', 2, 'kurtis', 'Handblock, chikankari and daily kurtis', 10, 5),
(15, 'Gowns', 2, 'gowns', 'Floor-length embroidered and reception gowns', 7, 6);

-- Curated Collections
INSERT INTO collections (id, name, slug, description, sort_order) VALUES
(1, 'New Arrivals', 'new-arrivals', 'Fresh weaves and silhouettes added this week', 1),
(2, 'Best Sellers', 'best-sellers', 'Most loved sarees and dresses by our patrons', 2),
(3, 'Wedding', 'wedding', 'Bridal Kanjeevarams, Banarasis and reception gowns', 3),
(4, 'Festive', 'festive', 'Celebratory zari, gota patti and jewel-toned drapes', 4),
(5, 'Sale', 'sale', 'Seasonal archive & special value offers', 5);

-- Products
INSERT INTO products (id, name, slug, description, category_id, product_type, fabric, occasion, pattern, work_type, brand, base_price, mrp, gst_rate, hsn_code, dimensions, care_instructions, saree_length_meters, blouse_piece_included, blouse_length_meters, fall_pico_available, fit_type, dress_length, popularity_score, average_rating, review_count, status) VALUES
(1, 'Royal Crimson Kanjeevaram Silk Saree', 'royal-crimson-kanjeevaram-silk-saree', 'Handwoven pure mulberry silk Kanjeevaram saree featuring temple border and rich gold zari pallu.', 8, 'SAREE', 'Silk', 'Wedding', 'Traditional Border', 'Zari', 'Ahaan Collection Heritage', 14999.00, 18999.00, 5.00, '5007', '5.5m Saree + 0.8m Blouse', 'Dry clean only. Store wrapped in muslin cloth away from direct sunlight.', 5.50, TRUE, 0.80, TRUE, NULL, NULL, 98, 4.85, 2, 'PUBLISHED'),
(2, 'Varanasi Emerald Banarasi Brocade Saree', 'varanasi-emerald-banarasi-brocade-saree', 'Rich emerald green Banarasi silk saree woven with intricate kadhua floral jaal in antique gold zari.', 7, 'SAREE', 'Silk', 'Festive', 'Floral Jaal', 'Zari', 'Ahaan Collection Heritage', 11499.00, 14500.00, 5.00, '5007', '5.5m Saree + 0.85m Blouse', 'Dry clean only. Steam press on reverse.', 5.50, TRUE, 0.85, TRUE, NULL, NULL, 92, 4.70, 1, 'PUBLISHED'),
(3, 'Jaipur Ivory Cotton Mulmul Saree', 'jaipur-ivory-cotton-mulmul-saree', 'Featherlight handblock-printed cotton mulmul saree with indigo floral motifs for effortless daytime wear.', 4, 'SAREE', 'Cotton', 'Casual', 'Floral Print', 'Print', 'Ahaan Collection Looms', 2499.00, 3299.00, 5.00, '5208', '5.5m Saree + 0.8m Blouse', 'Gentle hand wash in cold water with mild detergent. Dry in shade.', 5.50, TRUE, 0.80, TRUE, NULL, NULL, 85, 4.60, 1, 'PUBLISHED'),
(4, 'Blush Rose Sequin Georgette Saree', 'blush-rose-sequin-georgette-saree', 'Contemporary blush pink pure georgette saree accented with delicate tonal sequin and thread embroidery.', 5, 'SAREE', 'Georgette', 'Party', 'Solid with Border', 'Embroidery', 'Ahaan Collection Studio', 5999.00, 7999.00, 5.00, '5407', '5.5m Saree + 0.8m Blouse', 'Dry clean recommended.', 5.50, TRUE, 0.80, TRUE, NULL, NULL, 89, 4.50, 0, 'PUBLISHED'),
(5, 'Midnight Sapphire Chiffon Saree', 'midnight-sapphire-chiffon-saree', 'Fluid midnight blue chiffon saree with subtle zari piping and unstitched satin-silk blouse.', 6, 'SAREE', 'Chiffon', 'Party', 'Solid', 'Zari', 'Ahaan Collection Studio', 3899.00, 4999.00, 5.00, '5407', '5.5m Saree + 0.8m Blouse', 'Dry clean only.', 5.50, TRUE, 0.80, TRUE, NULL, NULL, 74, 4.40, 0, 'PUBLISHED'),
(6, 'Zardozi Champagne Anarkali Ethnic Dress', 'zardozi-champagne-anarkali-ethnic-dress', 'Floor-sweeping champagne Chanderi silk Anarkali dress with hand-embroidered zardozi neckline and matching dupatta.', 12, 'DRESS', 'Silk', 'Festive', 'Embroidered Yoke', 'Embroidery', 'Ahaan Collection Couture', 6499.00, 8499.00, 12.00, '6204', 'Full Length 54 inches', 'Dry clean only.', NULL, FALSE, NULL, FALSE, 'Flared', 'Maxi (54 in)', 91, 4.80, 1, 'PUBLISHED'),
(7, 'Indigo Handblock Cotton Kurti', 'indigo-handblock-cotton-kurti', 'Straight-cut pure cotton kurti featuring traditional Dabu indigo prints and wooden button placket.', 14, 'DRESS', 'Cotton', 'Casual', 'Handblock Print', 'Print', 'Ahaan Collection Looms', 1399.00, 1899.00, 5.00, '6206', 'Length 44 inches', 'Machine wash cold gentle cycle.', NULL, FALSE, NULL, FALSE, 'Regular', 'Knee Length (44 in)', 88, 4.65, 1, 'PUBLISHED'),
(8, 'Velvet Wine Evening Reception Gown', 'velvet-wine-evening-reception-gown', 'Sculpted wine-toned silk-velvet evening gown with hand-beaded bodice and dramatic drape.', 15, 'DRESS', 'Velvet', 'Wedding', 'Beaded Bodice', 'Embroidery', 'Ahaan Collection Couture', 9999.00, 12999.00, 12.00, '6204', 'Length 58 inches', 'Dry clean only.', NULL, FALSE, NULL, FALSE, 'A-Line', 'Floor Length (58 in)', 82, 4.90, 0, 'PUBLISHED'),
(9, 'Sage Green Linen Wrap Western Dress', 'sage-green-linen-wrap-western-dress', 'Breathable sage green linen-cotton wrap midi dress with adjustable waist tie and side pockets.', 13, 'DRESS', 'Linen', 'Casual', 'Solid', 'Minimal', 'Ahaan Collection Studio', 2799.00, 3499.00, 12.00, '6204', 'Length 46 inches', 'Gentle wash cold, steam iron.', NULL, FALSE, NULL, FALSE, 'Relaxed Wrap', 'Midi (46 in)', 79, 4.55, 0, 'PUBLISHED'),
(10, 'Ruby Red Silk Designer Pre-Draped Saree', 'ruby-red-silk-designer-pre-draped-saree', 'Effortless 1-minute pre-stitched ruby red silk saree with belted waist and embroidered blouse.', 9, 'SAREE', 'Silk', 'Party', 'Pre-Draped', 'Embroidery', 'Ahaan Collection Couture', 8499.00, 10999.00, 5.00, '5007', 'Pre-draped 5.5m', 'Dry clean only.', 5.50, TRUE, 0.85, FALSE, NULL, NULL, 95, 4.75, 0, 'PUBLISHED');

-- Variants (BR-1: unique SKU and independent stock)
INSERT INTO variants (product_id, sku, size, colour, colour_hex, price, stock, weight_grams) VALUES
(1, 'AHN-KAN-RED-FS', 'FREE_SIZE', 'Crimson Red', '#9B1B30', 14999.00, 8, 680),
(1, 'AHN-KAN-MAR-FS', 'FREE_SIZE', 'Maroon Gold', '#6A1220', 15499.00, 3, 680),
(2, 'AHN-BAN-EMR-FS', 'FREE_SIZE', 'Emerald Green', '#145A32', 11499.00, 6, 620),
(3, 'AHN-COT-IVR-FS', 'FREE_SIZE', 'Ivory Indigo', '#F7F3E9', 2499.00, 18, 380),
(4, 'AHN-GEO-BLS-FS', 'FREE_SIZE', 'Blush Rose', '#E6B8B7', 5999.00, 10, 480),
(5, 'AHN-CHF-SAP-FS', 'FREE_SIZE', 'Midnight Sapphire', '#1A2B5C', 3899.00, 0, 390),
(6, 'AHN-ANA-CHM-S', 'S', 'Champagne Gold', '#DFC9A6', 6499.00, 4, 720),
(6, 'AHN-ANA-CHM-M', 'M', 'Champagne Gold', '#DFC9A6', 6499.00, 7, 720),
(6, 'AHN-ANA-CHM-L', 'L', 'Champagne Gold', '#DFC9A6', 6499.00, 5, 720),
(6, 'AHN-ANA-CHM-XL', 'XL', 'Champagne Gold', '#DFC9A6', 6499.00, 2, 720),
(7, 'AHN-KUR-IND-S', 'S', 'Indigo', '#243B6B', 1399.00, 12, 280),
(7, 'AHN-KUR-IND-M', 'M', 'Indigo', '#243B6B', 1399.00, 15, 280),
(7, 'AHN-KUR-IND-L', 'L', 'Indigo', '#243B6B', 1399.00, 9, 280),
(8, 'AHN-GWN-WIN-S', 'S', 'Wine', '#5C162E', 9999.00, 3, 950),
(8, 'AHN-GWN-WIN-M', 'M', 'Wine', '#5C162E', 9999.00, 4, 950),
(9, 'AHN-WST-SAG-S', 'S', 'Sage Green', '#87A98B', 2799.00, 10, 350),
(9, 'AHN-WST-SAG-M', 'M', 'Sage Green', '#87A98B', 2799.00, 11, 350),
(10, 'AHN-DES-RUB-FS', 'FREE_SIZE', 'Ruby Red', '#A6192E', 8499.00, 5, 590);

-- Product Media
INSERT INTO product_media (product_id, url, media_type, alt_text, sort_order) VALUES
(1, 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Royal Crimson Kanjeevaram Silk Saree front drape', 1),
(1, 'https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Royal Crimson Kanjeevaram zari pallu detail', 2),
(2, 'https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Varanasi Emerald Banarasi Brocade Saree', 1),
(3, 'https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Jaipur Ivory Cotton Mulmul Saree', 1),
(4, 'https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Blush Rose Sequin Georgette Saree', 1),
(5, 'https://images.unsplash.com/photo-1610030469668-8e9f641aaf27?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Midnight Sapphire Chiffon Saree', 1),
(6, 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Zardozi Champagne Anarkali Ethnic Dress', 1),
(7, 'https://images.unsplash.com/photo-1583391733975-5499a01b983b?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Indigo Handblock Cotton Kurti', 1),
(8, 'https://images.unsplash.com/photo-1566174053879-31528523f8ae?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Velvet Wine Evening Reception Gown', 1),
(9, 'https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Sage Green Linen Wrap Western Dress', 1),
(10, 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=900&q=80', 'IMAGE', 'Ruby Red Silk Designer Pre-Draped Saree', 1);

-- Collection Mappings
INSERT INTO product_collections (product_id, collection_id) VALUES
(1, 2), (1, 3),
(2, 1), (2, 3), (2, 4),
(3, 1), (3, 5),
(4, 1), (4, 4),
(6, 2), (6, 4),
(7, 2), (7, 5),
(8, 3),
(9, 1),
(10, 1), (10, 2), (10, 4);

-- Reviews
INSERT INTO reviews (product_id, user_id, rating, title, comment, verified_buyer, status) VALUES
(1, 5, 5, 'Heirloom quality weave!', 'The crimson shade and pure gold zari border looked breathtaking at my sister''s wedding.', TRUE, 'APPROVED'),
(6, 5, 5, 'Fits like a dream', 'Ordered size M and opted for custom length. The zardozi work is very refined.', TRUE, 'APPROVED');

-- Coupons
INSERT INTO coupons (code, description, discount_type, discount_value, max_discount_amount, min_order_value, stackable, usage_limit, valid_from, valid_until, active) VALUES
('WELCOME10', '10% off on your first Ahaan Collection order (up to Rs. 1500)', 'PERCENTAGE', 10.00, 1500.00, 1499.00, FALSE, 500, '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE),
('FESTIVE500', 'Flat Rs. 500 off on orders above Rs. 4999', 'FLAT', 500.00, NULL, 4999.00, FALSE, 300, '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE),
('FREESHIP', 'Free express shipping on all orders above Rs. 999', 'FREE_SHIPPING', 0.00, NULL, 999.00, TRUE, 1000, '2026-01-01 00:00:00', '2027-12-31 23:59:59', TRUE);

-- Serviceable Pincodes
INSERT INTO serviceable_pincodes (pincode, city, state, zone, cod_available, estimated_days, serviceable) VALUES
('560001', 'Bengaluru', 'Karnataka', 'SOUTH', TRUE, 2, TRUE),
('560011', 'Bengaluru', 'Karnataka', 'SOUTH', TRUE, 2, TRUE),
('560038', 'Bengaluru', 'Karnataka', 'SOUTH', TRUE, 2, TRUE),
('400001', 'Mumbai', 'Maharashtra', 'WEST', TRUE, 3, TRUE),
('110001', 'New Delhi', 'Delhi', 'NORTH', TRUE, 4, TRUE),
('600001', 'Chennai', 'Tamil Nadu', 'SOUTH', TRUE, 2, TRUE),
('700001', 'Kolkata', 'West Bengal', 'EAST', TRUE, 4, TRUE),
('500001', 'Hyderabad', 'Telangana', 'SOUTH', TRUE, 3, TRUE),
('302001', 'Jaipur', 'Rajasthan', 'NORTH', TRUE, 4, TRUE),
('795001', 'Imphal', 'Manipur', 'NORTH_EAST', FALSE, 7, TRUE);

-- Shipping Rules
INSERT INTO shipping_rules (name, zone, min_weight_grams, max_weight_grams, min_order_value, shipping_fee, free_shipping_threshold, active) VALUES
('Standard National Shipping', 'ALL', 0, 50000, 0.00, 99.00, 1999.00, TRUE),
('South Zone Express', 'SOUTH', 0, 5000, 0.00, 69.00, 1499.00, TRUE);

-- CMS Banners & Static Pages
INSERT INTO banner_pages (title, slug, content, image_url, link_url, placement, status, sort_order) VALUES
('Free Fall & Pico + Express Shipping on Orders Above Rs. 1,999 | Use Code WELCOME10', 'announcement-top', 'Free shipping above Rs. 1,999', NULL, '/shop', 'ANNOUNCEMENT', 'PUBLISHED', 1),
('Handwoven Bridal Kanjeevarams & Banarasis', 'hero-bridal', 'Discover heirloom pure silk weaves crafted by master artisans.', 'https://images.unsplash.com/photo-1610030469983-98e550d6193c?auto=format&fit=crop&w=1400&q=80', '/shop?collection=wedding', 'HERO_SLIDER', 'PUBLISHED', 1),
('Festive Couture Dresses & Anarkalis', 'hero-dresses', 'Contemporary silhouettes tailored with traditional zardozi and chikankari.', 'https://images.unsplash.com/photo-1595777457583-95e059d581b8?auto=format&fit=crop&w=1400&q=80', '/shop?category=dresses', 'HERO_SLIDER', 'PUBLISHED', 2),
('About Ahaan Collection', 'about', 'Ahaan Collection Heritage Sarees & Dresses celebrates India''s living textile traditions while offering contemporary silhouettes and custom tailoring.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 1),
('Shipping Policy', 'shipping-policy', 'Orders are dispatched within 24-48 hours. Custom-stitched orders require 5-7 additional business days. Free shipping applies on orders above Rs. 1,999.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 2),
('Return & Exchange Policy', 'return-policy', 'Sarees have a 5-7 day return window and Dresses have a 10-day return window from delivery. Custom-stitched items, fall/pico-altered sarees, and final-sale items are non-returnable.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 3),
('Privacy Policy', 'privacy-policy', 'We respect your privacy and comply with applicable data protection laws. You may request access or deletion/anonymization of your personal data at any time from your profile.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 4),
('Terms & Conditions', 'terms', 'All prices shown on Ahaan Collection are inclusive of applicable GST. Payment processing is handled via PCI DSS compliant gateways.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 5),
('Frequently Asked Questions', 'faq', 'Q: Are blouse pieces included with sarees? A: Most heritage sarees include an unstitched 0.8m blouse piece; check the product specification table.', NULL, NULL, 'STATIC_PAGE', 'PUBLISHED', 6),
('How to Care for Pure Kanjeevaram & Banarasi Silks', 'blog-silk-care', 'Pure mulberry silk and real zari weaves deserve gentle care: always dry clean, refold every 3 months along different creases, and wrap in breathable unbleached muslin.', 'https://images.unsplash.com/photo-1583391733956-6c78276477e2?auto=format&fit=crop&w=900&q=80', NULL, 'BLOG', 'PUBLISHED', 1);
