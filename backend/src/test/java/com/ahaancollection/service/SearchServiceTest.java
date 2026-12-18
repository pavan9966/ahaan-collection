package com.ahaancollection.service;

import com.ahaancollection.entity.Category;
import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.Variant;
import com.ahaancollection.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchServiceTest {

    @Mock
    private ProductRepository productRepo;

    @Test
    @SuppressWarnings("unchecked")
    void searchToleratesCommonTyposAndMatchesSku() {
        Category cat = new Category();
        cat.setName("Kanjeevaram Sarees");

        Product p = new Product();
        p.setId(1L);
        p.setName("Royal Crimson Kanjeevaram Silk Saree");
        p.setFabric("Silk");
        p.setOccasion("Wedding");
        p.setCategory(cat);
        p.setStatus("PUBLISHED");
        p.setBasePrice(new BigDecimal("14999"));

        Variant v = new Variant();
        v.setSku("AHN-KAN-RED-FS");
        v.setColour("Crimson Red");
        p.setVariants(List.of(v));

        when(productRepo.findAll()).thenReturn(List.of(p));
        SearchService searchService = new SearchService(productRepo);

        // Typo: "kanjevaram" (missing an 'e')
        Map<String, Object> typoRes = searchService.search("kanjevaram");
        assertEquals(1, typoRes.get("count"));

        // SKU search
        Map<String, Object> skuRes = searchService.search("AHN-KAN-RED-FS");
        assertEquals(1, skuRes.get("count"));

        // No results returns helpful suggestions
        Map<String, Object> emptyRes = searchService.search("nonexistentxyz123");
        assertEquals(0, emptyRes.get("count"));
        assertFalse(((List<String>) emptyRes.get("suggestions")).isEmpty());
    }
}
