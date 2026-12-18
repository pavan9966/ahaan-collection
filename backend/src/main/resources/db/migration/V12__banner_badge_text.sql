-- Add badge_text column to banner_pages for editable hero slider pill badge text
ALTER TABLE banner_pages
  ADD COLUMN badge_text VARCHAR(120);

UPDATE banner_pages SET badge_text = 'FESTIVE & BRIDAL 2026' WHERE slug = 'hero-bridal' AND badge_text IS NULL;
UPDATE banner_pages SET badge_text = 'HERITAGE SILK EDIT'    WHERE slug = 'hero-dresses' AND badge_text IS NULL;
UPDATE banner_pages SET badge_text = 'ARTISAN LOOMS'         WHERE slug = 'hero-handloom-weave' AND badge_text IS NULL;
