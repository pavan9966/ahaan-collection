package com.ahaancollection.controller;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.Product;
import com.ahaancollection.repository.ProductRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * NFR-20: Dynamic XML Sitemap generation for SEO.
 */
@RestController
public class SeoController {

    private final ProductRepository productRepo;
    private final AppProperties props;

    public SeoController(ProductRepository productRepo, AppProperties props) {
        this.productRepo = productRepo;
        this.props = props;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> sitemap() {
        String base = props.getFrontendUrl();
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        xml.append("  <url><loc>").append(base).append("/</loc></url>\n");
        xml.append("  <url><loc>").append(base).append("/shop</loc></url>\n");
        List<Product> products = productRepo.findAll();
        for (Product p : products) {
            if ("PUBLISHED".equals(p.getStatus())) {
                xml.append("  <url><loc>").append(base).append("/product/").append(p.getSlug()).append("</loc></url>\n");
            }
        }
        xml.append("</urlset>");
        return ResponseEntity.ok(xml.toString());
    }
}
