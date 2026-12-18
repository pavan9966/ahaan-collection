-- Fix seeded user password hashes to match "Ahaan Collection@2026" and clear any lockout from failed attempts
UPDATE users
SET password_hash = '$2a$10$a1U1LbyMeXXvZIYVhZCTEO6n1MHRUWAni1Tl9vcOlrojYcqd7GzJm',
    failed_login_attempts = 0,
    locked_until = NULL
WHERE email IN (
    'owner@Ahaan Collectionboutique.in',
    'catalogue@Ahaan Collectionboutique.in',
    'orders@Ahaan Collectionboutique.in',
    'marketing@Ahaan Collectionboutique.in',
    'priya@example.com'
);
