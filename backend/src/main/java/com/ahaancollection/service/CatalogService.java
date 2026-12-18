package com.ahaancollection.service;

import com.ahaancollection.entity.*;
import com.ahaancollection.exception.ApiException;
import com.ahaancollection.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final CollectionRepository collectionRepo;
    private final VariantRepository variantRepo;
    private final ProductMediaRepository mediaRepo;
    private final RecentlyViewedRepository recentlyViewedRepo;
    private final AuditService auditService;

    @PersistenceContext
    private EntityManager entityManager;

    public CatalogService(ProductRepository productRepo, CategoryRepository categoryRepo,
                          CollectionRepository collectionRepo, VariantRepository variantRepo,
                          ProductMediaRepository mediaRepo,
                          RecentlyViewedRepository recentlyViewedRepo, AuditService auditService) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.collectionRepo = collectionRepo;
        this.variantRepo = variantRepo;
        this.mediaRepo = mediaRepo;
        this.recentlyViewedRepo = recentlyViewedRepo;
        this.auditService = auditService;
    }

    public List<Category> getAllActiveCategories() {
        return categoryRepo.findByActiveTrueOrderBySortOrderAsc();
    }

    public List<com.ahaancollection.entity.Collection> getAllCollections() {
        return collectionRepo.findByActiveTrueOrderBySortOrderAsc();
    }

    public Page<Product> filterProducts(
            String categorySlug, String collectionSlug, String productType,
            String fabric, String colour, String size, String occasion,
            String pattern, String workType, String brand,
            BigDecimal minPrice, BigDecimal maxPrice, Boolean inStockOnly,
            String sortBy, int page, int pageSize
    ) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), "PUBLISHED"));

            if (categorySlug != null && !categorySlug.isBlank()) {
                Category cat = categoryRepo.findBySlug(categorySlug).orElse(null);
                if (cat != null) {
                    List<Long> catIds = new ArrayList<>();
                    catIds.add(cat.getId());
                    categoryRepo.findByParentIdAndActiveTrueOrderBySortOrderAsc(cat.getId())
                            .forEach(sub -> catIds.add(sub.getId()));
                    predicates.add(root.get("category").get("id").in(catIds));
                }
            }
            if (collectionSlug != null && !collectionSlug.isBlank()) {
                Join<Product, com.ahaancollection.entity.Collection> colJoin = root.join("collections");
                predicates.add(cb.equal(colJoin.get("slug"), collectionSlug));
            }
            if (productType != null && !productType.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("productType")), productType.toUpperCase()));
            }
            if (fabric != null && !fabric.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("fabric")), fabric.toLowerCase()));
            }
            if (occasion != null && !occasion.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("occasion")), occasion.toLowerCase()));
            }
            if (pattern != null && !pattern.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("pattern")), pattern.toLowerCase()));
            }
            if (workType != null && !workType.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("workType")), workType.toLowerCase()));
            }
            if (brand != null && !brand.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("basePrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), maxPrice));
            }
            if ((colour != null && !colour.isBlank()) || (size != null && !size.isBlank()) || Boolean.TRUE.equals(inStockOnly)) {
                Join<Product, Variant> varJoin = root.join("variants");
                if (colour != null && !colour.isBlank()) {
                    predicates.add(cb.like(cb.lower(varJoin.get("colour")), "%" + colour.toLowerCase() + "%"));
                }
                if (size != null && !size.isBlank()) {
                    predicates.add(cb.equal(cb.upper(varJoin.get("size")), size.toUpperCase()));
                }
                if (Boolean.TRUE.equals(inStockOnly)) {
                    predicates.add(cb.greaterThan(cb.diff(varJoin.get("stock"), varJoin.get("reservedStock")), 0));
                }
                query.distinct(true);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Sort sort = switch (sortBy == null ? "popularity" : sortBy) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "basePrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "basePrice");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "rating" -> Sort.by(Sort.Direction.DESC, "averageRating");
            case "discount" -> Sort.by(Sort.Direction.DESC, "mrp");
            default -> Sort.by(Sort.Direction.DESC, "popularityScore");
        };

        return productRepo.findAll(spec, PageRequest.of(page, Math.min(pageSize, 48), sort));
    }

    public Product getProductBySlug(String slug) {
        return productRepo.findBySlug(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + slug));
    }

    public List<Product> getRelatedProducts(Product product) {
        return productRepo.findTop8ByStatusAndCategoryIdAndIdNotOrderByPopularityScoreDesc(
                "PUBLISHED", product.getCategory().getId(), product.getId());
    }

    @Transactional
    public void recordRecentlyViewed(Long userId, String sessionId, Long productId) {
        RecentlyViewed rv = new RecentlyViewed();
        rv.setUserId(userId);
        rv.setSessionId(sessionId);
        rv.setProductId(productId);
        recentlyViewedRepo.save(rv);
    }

    public List<Product> getRecentlyViewed(Long userId, String sessionId) {
        List<RecentlyViewed> list = userId != null
                ? recentlyViewedRepo.findTop12ByUserIdOrderByViewedAtDesc(userId)
                : (sessionId != null ? recentlyViewedRepo.findTop12BySessionIdOrderByViewedAtDesc(sessionId) : List.of());
        List<Long> ids = list.stream().map(RecentlyViewed::getProductId).distinct().limit(8).toList();
        return productRepo.findAllById(ids);
    }

    @Transactional
    public Category saveCategory(Category category) {
        Category saved = categoryRepo.save(category);
        auditService.log("SAVE_CATEGORY", "Category", String.valueOf(saved.getId()), saved.getName());
        return saved;
    }

    @Transactional
    public Product saveProduct(Product product, Long categoryId) {
        Category cat = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid category ID."));

        if (product.getId() != null) {
            Product existing = productRepo.findById(product.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
            existing.setName(product.getName());
            String desiredSlug = (product.getSlug() != null && !product.getSlug().isBlank())
                    ? product.getSlug()
                    : product.getName();
            existing.setSlug(ensureUniqueSlug(desiredSlug, existing.getId()));
            existing.setDescription(product.getDescription());
            existing.setCategory(cat);
            existing.setProductType(product.getProductType());
            existing.setFabric(product.getFabric());
            existing.setOccasion(product.getOccasion());
            existing.setWorkType(product.getWorkType());
            existing.setBasePrice(product.getBasePrice());
            existing.setMrp(product.getMrp());
            if (existing.getGstRate() == null) {
                existing.setGstRate(new BigDecimal("5.00"));
            }
            if (product.getMedia() != null && !product.getMedia().isEmpty()) {
                for (ProductMedia m : product.getMedia()) {
                    if (m.getId() == null) {
                        m.setProduct(existing);
                        existing.getMedia().add(m);
                    }
                }
            }
            Product saved = productRepo.save(existing);
            auditService.log("UPDATE_PRODUCT", "Product", String.valueOf(saved.getId()), saved.getName());
            return saved;
        }

        product.setCategory(cat);
        String desiredSlug = (product.getSlug() != null && !product.getSlug().isBlank())
                ? product.getSlug()
                : product.getName();
        product.setSlug(ensureUniqueSlug(desiredSlug, null));
        if (product.getGstRate() == null) {
            product.setGstRate(new BigDecimal("5.00"));
        }
        if (product.getVariants() != null) {
            product.getVariants().forEach(v -> v.setProduct(product));
        }
        if (product.getMedia() != null) {
            product.getMedia().forEach(m -> m.setProduct(product));
        }
        Product saved = productRepo.save(product);
        auditService.log("SAVE_PRODUCT", "Product", String.valueOf(saved.getId()), saved.getName());
        return saved;
    }

    private String ensureUniqueSlug(String raw, Long excludeProductId) {
        String base = (raw == null ? "" : raw)
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (base.isBlank()) {
            base = "product";
        }
        if (base.length() > 200) {
            base = base.substring(0, 200);
        }
        String candidate = base;
        int suffix = 2;
        while (true) {
            Optional<Product> conflict = productRepo.findBySlug(candidate);
            if (conflict.isEmpty() || (excludeProductId != null && conflict.get().getId().equals(excludeProductId))) {
                return candidate;
            }
            candidate = base + "-" + suffix++;
        }
    }

    @Transactional
    public Product duplicateProduct(Long productId) {
        Product src = productRepo.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
        Product copy = new Product();
        copy.setName(src.getName() + " (Copy)");
        copy.setSlug(src.getSlug() + "-copy-" + System.currentTimeMillis() % 10000);
        copy.setDescription(src.getDescription());
        copy.setCategory(src.getCategory());
        copy.setProductType(src.getProductType());
        copy.setFabric(src.getFabric());
        copy.setOccasion(src.getOccasion());
        copy.setPattern(src.getPattern());
        copy.setWorkType(src.getWorkType());
        copy.setBrand(src.getBrand());
        copy.setBasePrice(src.getBasePrice());
        copy.setMrp(src.getMrp());
        copy.setGstRate(src.getGstRate());
        copy.setStatus("DRAFT");
        for (Variant v : src.getVariants()) {
            Variant nv = new Variant();
            nv.setProduct(copy);
            nv.setSku(v.getSku() + "-CPY" + System.currentTimeMillis() % 1000);
            nv.setSize(v.getSize());
            nv.setColour(v.getColour());
            nv.setColourHex(v.getColourHex());
            nv.setPrice(v.getPrice());
            nv.setStock(v.getStock());
            nv.setWeightGrams(v.getWeightGrams());
            copy.getVariants().add(nv);
        }
        Product saved = productRepo.save(copy);
        auditService.log("DUPLICATE_PRODUCT", "Product", String.valueOf(saved.getId()), "From " + productId);
        return saved;
    }

    @Transactional
    public Product updateProductStatus(Long productId, String status) {
        Product p = productRepo.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
        p.setStatus(status);
        Product saved = productRepo.save(p);
        auditService.log("UPDATE_PRODUCT_STATUS", "Product", String.valueOf(productId), "Status -> " + status);
        return saved;
    }

    @Transactional
    public Variant updateVariantStock(Long variantId, int stock) {
        if (stock < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Stock cannot be negative.");
        }
        Variant v = variantRepo.findById(variantId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Variant not found."));
        v.setStock(stock);
        Variant saved = variantRepo.save(v);
        auditService.log("UPDATE_VARIANT_STOCK", "Variant", String.valueOf(variantId), "Stock -> " + stock);
        return saved;
    }

    @Transactional
    public ProductMedia addProductMedia(Long productId, String url, String mediaType, String altText) {
        Product p = productRepo.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));
        ProductMedia media = new ProductMedia();
        media.setProduct(p);
        media.setUrl(url);
        media.setMediaType(mediaType != null ? mediaType : "IMAGE");
        media.setAltText(altText != null ? altText : p.getName());
        media.setSortOrder(p.getMedia().size() + 1);
        ProductMedia saved = mediaRepo.save(media);
        auditService.log("ADD_PRODUCT_MEDIA", "Product", String.valueOf(productId), url);
        return saved;
    }

    @Transactional
    public void deleteProductMedia(Long mediaId) {
        mediaRepo.deleteById(mediaId);
        auditService.log("DELETE_PRODUCT_MEDIA", "ProductMedia", String.valueOf(mediaId), "Removed media");
    }

    @Transactional
    public String deleteProduct(Long productId) {
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found."));

        // Remove transient customer/join references so deletion never fails on cart, wishlist, or reviews
        entityManager.createNativeQuery("DELETE FROM cart_items WHERE variant_id IN (SELECT id FROM variants WHERE product_id = :pid)")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM stock_alerts WHERE variant_id IN (SELECT id FROM variants WHERE product_id = :pid)")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM stock_reservations WHERE variant_id IN (SELECT id FROM variants WHERE product_id = :pid)")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM wishlists WHERE product_id = :pid")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM recently_viewed WHERE product_id = :pid")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM product_collections WHERE product_id = :pid")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM reviews WHERE product_id = :pid")
                .setParameter("pid", productId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM product_questions WHERE product_id = :pid")
                .setParameter("pid", productId).executeUpdate();

        Number orderRefs = (Number) entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM order_items WHERE variant_id IN (SELECT id FROM variants WHERE product_id = :pid)")
                .setParameter("pid", productId)
                .getSingleResult();

        if (orderRefs != null && orderRefs.longValue() > 0) {
            // Preserve historical order integrity while removing the product from storefront and admin catalogue
            product.setStatus("DELETED");
            productRepo.save(product);
            auditService.log("DELETE_PRODUCT", "Product", String.valueOf(productId), "Archived ordered product " + product.getName());
            return "Product removed from catalogue (order history preserved).";
        }

        entityManager.flush();
        entityManager.clear();
        productRepo.deleteById(productId);
        auditService.log("DELETE_PRODUCT", "Product", String.valueOf(productId), "Deleted product " + product.getName());
        return "Product deleted.";
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        if (!categoryRepo.existsById(categoryId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Category not found.");
        }
        Number productRefs = (Number) entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM products WHERE category_id = :cid AND status <> 'DELETED'")
                .setParameter("cid", categoryId)
                .getSingleResult();
        if (productRefs != null && productRefs.longValue() > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot delete category with active products. Reassign or delete those products first.");
        }
        Number childRefs = (Number) entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM categories WHERE parent_id = :cid")
                .setParameter("cid", categoryId)
                .getSingleResult();
        if (childRefs != null && childRefs.longValue() > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot delete category that has subcategories.");
        }
        categoryRepo.deleteById(categoryId);
        auditService.log("DELETE_CATEGORY", "Category", String.valueOf(categoryId), "Deleted category");
    }

    @Transactional
    public int importProductsCsv(MultipartFile file) {
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] cols = line.split(",");
                if (cols.length < 7) continue;
                Product p = new Product();
                p.setName(cols[0].trim());
                p.setSlug(cols[1].trim());
                Long catId = Long.parseLong(cols[2].trim());
                p.setCategory(categoryRepo.findById(catId).orElseThrow());
                p.setProductType(cols[3].trim());
                p.setFabric(cols[4].trim());
                p.setBasePrice(new BigDecimal(cols[5].trim()));
                p.setMrp(new BigDecimal(cols[6].trim()));
                p.setStatus("PUBLISHED");
                Variant v = new Variant();
                v.setProduct(p);
                v.setSku(cols.length > 7 ? cols[7].trim() : "SKU-" + System.nanoTime());
                v.setColour(cols.length > 8 ? cols[8].trim() : "Assorted");
                v.setSize(cols.length > 9 ? cols[9].trim() : "FREE_SIZE");
                v.setPrice(p.getBasePrice());
                v.setStock(cols.length > 10 ? Integer.parseInt(cols[10].trim()) : 10);
                p.getVariants().add(v);
                productRepo.save(p);
                count++;
            }
            auditService.log("BULK_IMPORT_CSV", "Product", "BATCH", "Imported " + count + " products");
            return count;
        } catch (Exception e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CSV import failed: " + e.getMessage());
        }
    }

    public String exportProductsCsv() {
        List<Product> all = productRepo.findAll();
        StringBuilder sb = new StringBuilder("id,name,slug,category,type,fabric,basePrice,mrp,status,totalStock\n");
        for (Product p : all) {
            int totalStock = p.getVariants().stream().mapToInt(Variant::getAvailableStock).sum();
            sb.append(p.getId()).append(",")
              .append(escapeCsv(p.getName())).append(",")
              .append(p.getSlug()).append(",")
              .append(escapeCsv(p.getCategory().getName())).append(",")
              .append(p.getProductType()).append(",")
              .append(escapeCsv(p.getFabric())).append(",")
              .append(p.getBasePrice()).append(",")
              .append(p.getMrp()).append(",")
              .append(p.getStatus()).append(",")
              .append(totalStock).append("\n");
        }
        return sb.toString();
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }
}
