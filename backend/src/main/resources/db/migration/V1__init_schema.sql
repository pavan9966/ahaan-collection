-- Ahaan Collection Saree & Dress E-Commerce Initial Schema (MySQL 8+)

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    password_hash VARCHAR(255),
    role VARCHAR(40) NOT NULL DEFAULT 'CUSTOMER',
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified BOOLEAN NOT NULL DEFAULT FALSE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until DATETIME NULL,
    marketing_opt_in BOOLEAN NOT NULL DEFAULT TRUE,
    two_factor_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    social_provider VARCHAR(30) NULL,
    social_provider_id VARCHAR(120) NULL,
    anonymized BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    line1 VARCHAR(255) NOT NULL,
    line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    type VARCHAR(20) NOT NULL DEFAULT 'SHIPPING',
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE otp_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    identifier VARCHAR(160) NOT NULL,
    purpose VARCHAR(40) NOT NULL,
    code VARCHAR(16) NOT NULL,
    expires_at DATETIME NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_identifier_purpose (identifier, purpose)
);

CREATE TABLE stitching_measurements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    profile_name VARCHAR(80) NOT NULL,
    preferred_dress_size VARCHAR(20),
    bust_inches DECIMAL(5,2),
    waist_inches DECIMAL(5,2),
    hip_inches DECIMAL(5,2),
    shoulder_inches DECIMAL(5,2),
    sleeve_length_inches DECIMAL(5,2),
    blouse_length_inches DECIMAL(5,2),
    dress_length_inches DECIMAL(5,2),
    notes VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_measurement_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    parent_id BIGINT NULL,
    slug VARCHAR(150) NOT NULL UNIQUE,
    description VARCHAR(500),
    image_url VARCHAR(500),
    return_window_days INT NOT NULL DEFAULT 7,
    seo_title VARCHAR(180),
    seo_description VARCHAR(320),
    sort_order INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES categories(id)
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(220) NOT NULL UNIQUE,
    description TEXT,
    category_id BIGINT NOT NULL,
    product_type VARCHAR(20) NOT NULL DEFAULT 'SAREE',
    fabric VARCHAR(80),
    occasion VARCHAR(80),
    pattern VARCHAR(80),
    work_type VARCHAR(80),
    brand VARCHAR(100) DEFAULT 'Ahaan Collection',
    base_price DECIMAL(10,2) NOT NULL,
    mrp DECIMAL(10,2) NOT NULL,
    gst_rate DECIMAL(5,2) NOT NULL DEFAULT 5.00,
    hsn_code VARCHAR(20) DEFAULT '5407',
    dimensions VARCHAR(160),
    care_instructions VARCHAR(500),
    saree_length_meters DECIMAL(4,2),
    blouse_piece_included BOOLEAN DEFAULT TRUE,
    blouse_length_meters DECIMAL(4,2),
    fall_pico_available BOOLEAN DEFAULT TRUE,
    fit_type VARCHAR(60),
    dress_length VARCHAR(60),
    size_chart_json TEXT,
    returnable BOOLEAN NOT NULL DEFAULT TRUE,
    final_sale BOOLEAN NOT NULL DEFAULT FALSE,
    popularity_score INT NOT NULL DEFAULT 0,
    average_rating DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    review_count INT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL DEFAULT 'PUBLISHED',
    seo_title VARCHAR(180),
    seo_description VARCHAR(320),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id),
    INDEX idx_product_status_cat (status, category_id),
    INDEX idx_product_fabric (fabric),
    INDEX idx_product_occasion (occasion)
);

CREATE TABLE variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    sku VARCHAR(80) NOT NULL UNIQUE,
    size VARCHAR(30) NOT NULL DEFAULT 'FREE_SIZE',
    colour VARCHAR(60) NOT NULL,
    colour_hex VARCHAR(16),
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    reserved_stock INT NOT NULL DEFAULT 0,
    weight_grams INT NOT NULL DEFAULT 450,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_variant_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE product_media (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    url VARCHAR(600) NOT NULL,
    media_type VARCHAR(20) NOT NULL DEFAULT 'IMAGE',
    alt_text VARCHAR(255),
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_media_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE collections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    slug VARCHAR(140) NOT NULL UNIQUE,
    description VARCHAR(500),
    banner_image_url VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE product_collections (
    product_id BIGINT NOT NULL,
    collection_id BIGINT NOT NULL,
    PRIMARY KEY (product_id, collection_id),
    CONSTRAINT fk_pc_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_pc_collection FOREIGN KEY (collection_id) REFERENCES collections(id) ON DELETE CASCADE
);

CREATE TABLE stock_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id BIGINT NOT NULL,
    email VARCHAR(160) NOT NULL,
    user_id BIGINT NULL,
    notified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_alert_variant FOREIGN KEY (variant_id) REFERENCES variants(id) ON DELETE CASCADE
);

CREATE TABLE carts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    session_id VARCHAR(120) NULL,
    coupon_code VARCHAR(40) NULL,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_cart_session (session_id)
);

CREATE TABLE cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cart_id BIGINT NOT NULL,
    variant_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price_snapshot DECIMAL(10,2) NOT NULL,
    fall_pico_selected BOOLEAN NOT NULL DEFAULT FALSE,
    petticoat_selected BOOLEAN NOT NULL DEFAULT FALSE,
    custom_stitching_selected BOOLEAN NOT NULL DEFAULT FALSE,
    stitching_notes VARCHAR(500),
    CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_item_variant FOREIGN KEY (variant_id) REFERENCES variants(id)
);

CREATE TABLE wishlists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    added_price DECIMAL(10,2) NOT NULL,
    notify_price_drop BOOLEAN NOT NULL DEFAULT TRUE,
    notify_back_in_stock BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_wishlist_user_product (user_id, product_id),
    CONSTRAINT fk_wishlist_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_wishlist_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE recently_viewed (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    session_id VARCHAR(120) NULL,
    product_id BIGINT NOT NULL,
    viewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rv_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(255),
    discount_type VARCHAR(30) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    max_discount_amount DECIMAL(10,2) NULL,
    min_order_value DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    buy_x_qty INT NULL,
    get_y_qty INT NULL,
    stackable BOOLEAN NOT NULL DEFAULT FALSE,
    usage_limit INT NULL,
    used_count INT NOT NULL DEFAULT 0,
    valid_from DATETIME NOT NULL,
    valid_until DATETIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE sale_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    discount_percent DECIMAL(5,2) NOT NULL,
    collection_slug VARCHAR(140),
    starts_at DATETIME NOT NULL,
    ends_at DATETIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE loyalty_accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    points_balance INT NOT NULL DEFAULT 0,
    store_credit_balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    referral_code VARCHAR(30) NOT NULL UNIQUE,
    CONSTRAINT fk_loyalty_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE loyalty_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loyalty_account_id BIGINT NOT NULL,
    points_delta INT NOT NULL DEFAULT 0,
    credit_delta DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    description VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lt_account FOREIGN KEY (loyalty_account_id) REFERENCES loyalty_accounts(id) ON DELETE CASCADE
);

CREATE TABLE referrals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    referrer_user_id BIGINT NOT NULL,
    referred_email VARCHAR(160) NOT NULL,
    referral_code VARCHAR(30) NOT NULL,
    reward_credited BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ref_user FOREIGN KEY (referrer_user_id) REFERENCES users(id)
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(40) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    guest_email VARCHAR(160),
    guest_phone VARCHAR(20),
    shipping_address_json TEXT NOT NULL,
    billing_address_json TEXT NOT NULL,
    delivery_preference VARCHAR(40) NOT NULL DEFAULT 'STANDARD',
    gift_wrap BOOLEAN NOT NULL DEFAULT FALSE,
    gift_message VARCHAR(300),
    status VARCHAR(40) NOT NULL DEFAULT 'PLACED',
    payment_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_method VARCHAR(30) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    shipping_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    cod_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    addon_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    gst_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    coupon_code VARCHAR(40),
    idempotency_key VARCHAR(120) UNIQUE,
    internal_notes TEXT,
    has_custom_stitching BOOLEAN NOT NULL DEFAULT FALSE,
    estimated_delivery_date DATE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id),
    INDEX idx_order_user (user_id),
    INDEX idx_order_status (status)
);

CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    variant_id BIGINT NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    sku VARCHAR(80) NOT NULL,
    size VARCHAR(30) NOT NULL,
    colour VARCHAR(60) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    tax_amount DECIMAL(10,2) NOT NULL,
    fall_pico_selected BOOLEAN NOT NULL DEFAULT FALSE,
    petticoat_selected BOOLEAN NOT NULL DEFAULT FALSE,
    custom_stitching_selected BOOLEAN NOT NULL DEFAULT FALSE,
    stitching_notes VARCHAR(500),
    returnable BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_oi_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_variant FOREIGN KEY (variant_id) REFERENCES variants(id)
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    gateway_provider VARCHAR(40) NOT NULL,
    gateway_reference VARCHAR(120),
    method VARCHAR(30) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
    failure_reason VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE shipments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    courier_name VARCHAR(80) NOT NULL,
    tracking_number VARCHAR(100),
    tracking_url VARCHAR(500),
    label_url VARCHAR(500),
    pickup_scheduled_at DATETIME NULL,
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_shipment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE return_refunds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_item_id BIGINT NOT NULL,
    request_type VARCHAR(20) NOT NULL DEFAULT 'RETURN',
    reason VARCHAR(500) NOT NULL,
    photo_urls_json TEXT,
    status VARCHAR(30) NOT NULL DEFAULT 'REQUESTED',
    refund_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    refund_method VARCHAR(40) DEFAULT 'ORIGINAL_SOURCE',
    admin_notes VARCHAR(500),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_rr_order_item FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE CASCADE
);

CREATE TABLE stock_reservations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    variant_id BIGINT NOT NULL,
    cart_id BIGINT NULL,
    order_id BIGINT NULL,
    quantity INT NOT NULL,
    expires_at DATETIME NOT NULL,
    released BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_sr_variant FOREIGN KEY (variant_id) REFERENCES variants(id) ON DELETE CASCADE
);

CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INT NOT NULL,
    title VARCHAR(160),
    comment TEXT NOT NULL,
    media_urls_json TEXT,
    verified_buyer BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL DEFAULT 'APPROVED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE product_questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    user_id BIGINT NULL,
    asker_name VARCHAR(100) NOT NULL,
    question VARCHAR(500) NOT NULL,
    answer VARCHAR(1000),
    answered_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pq_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE banner_pages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    slug VARCHAR(180) UNIQUE,
    content TEXT,
    image_url VARCHAR(500),
    link_url VARCHAR(500),
    placement VARCHAR(40) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PUBLISHED',
    sort_order INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT NULL,
    admin_email VARCHAR(160),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80),
    details TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE notification_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    recipient VARCHAR(160) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    template_type VARCHAR(60) NOT NULL,
    subject VARCHAR(200),
    body TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'SENT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE support_tickets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_number VARCHAR(40) NOT NULL UNIQUE,
    user_id BIGINT NULL,
    order_number VARCHAR(40) NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL,
    phone VARCHAR(20),
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    admin_reply TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE serviceable_pincodes (
    pincode VARCHAR(10) PRIMARY KEY,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zone VARCHAR(30) NOT NULL DEFAULT 'NATIONAL',
    cod_available BOOLEAN NOT NULL DEFAULT TRUE,
    estimated_days INT NOT NULL DEFAULT 4,
    serviceable BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE shipping_rules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    zone VARCHAR(30) NOT NULL DEFAULT 'ALL',
    min_weight_grams INT NOT NULL DEFAULT 0,
    max_weight_grams INT NOT NULL DEFAULT 50000,
    min_order_value DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    shipping_fee DECIMAL(10,2) NOT NULL DEFAULT 99.00,
    free_shipping_threshold DECIMAL(10,2) NOT NULL DEFAULT 1999.00,
    active BOOLEAN NOT NULL DEFAULT TRUE
);
