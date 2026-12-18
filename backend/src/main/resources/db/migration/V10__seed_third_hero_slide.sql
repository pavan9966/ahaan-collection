-- Ensure the 3rd hero slider exists in banner_pages so all 3 storefront hero slides are manageable in CMS & Pages
INSERT INTO banner_pages (title, slug, content, image_url, link_url, placement, status, sort_order)
SELECT
  'Pure Mulberry Silk Crafted on Traditional Looms',
  'hero-handloom-weave',
  'Each weave is hand-finished with complimentary fall & pico on orders above ₹1,999.',
  '/images/banners/hero-handloom-weave.jpg',
  '/shop?category=kanjeevaram-sarees',
  'HERO_SLIDER',
  'PUBLISHED',
  3
WHERE NOT EXISTS (
  SELECT 1 FROM banner_pages WHERE slug = 'hero-handloom-weave'
);
