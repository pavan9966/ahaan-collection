-- Add theme_color column to banner_pages for customizable hero slider theme colors
ALTER TABLE banner_pages
  ADD COLUMN theme_color VARCHAR(32) DEFAULT '#5e1322';
