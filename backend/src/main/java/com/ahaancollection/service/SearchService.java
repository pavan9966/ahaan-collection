package com.ahaancollection.service;

import com.ahaancollection.entity.Product;
import com.ahaancollection.entity.Variant;
import com.ahaancollection.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * FR-4.1 – FR-4.4: Keyword search across name, SKU, fabric, colour, category,
 * auto-suggestions, and Levenshtein typo tolerance.
 */
@Service
public class SearchService {

    private final ProductRepository productRepo;

    public SearchService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public Map<String, Object> search(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return Map.of("results", List.of(), "suggestions", List.of("Silk Saree", "Banarasi", "Anarkali", "Cotton Kurti"));
        }

        String q = rawQuery.trim().toLowerCase();
        String[] tokens = q.split("\\s+");
        List<Product> published = productRepo.findAll().stream()
                .filter(p -> "PUBLISHED".equals(p.getStatus()))
                .toList();

        List<ScoredProduct> scored = new ArrayList<>();
        for (Product p : published) {
            int score = computeMatchScore(p, q, tokens);
            if (score > 0) {
                scored.add(new ScoredProduct(p, score));
            }
        }

        scored.sort(Comparator.comparingInt((ScoredProduct sp) -> sp.score).reversed()
                .thenComparingInt(sp -> -sp.product.getPopularityScore()));

        List<Product> results = scored.stream().map(sp -> sp.product).toList();
        List<String> fallbackSuggestions = results.isEmpty()
                ? List.of("Kanjeevaram Silk Saree", "Banarasi Saree", "Cotton Kurti", "Ethnic Anarkali", "Party Gown")
                : List.of();

        return Map.of(
                "query", rawQuery,
                "count", results.size(),
                "results", results,
                "suggestions", fallbackSuggestions
        );
    }

    public List<String> autoSuggest(String prefix) {
        if (prefix == null || prefix.isBlank()) return List.of();
        String q = prefix.trim().toLowerCase();
        Set<String> suggestions = new LinkedHashSet<>();

        for (Product p : productRepo.quickSearch(q)) {
            suggestions.add(p.getName());
            if (p.getFabric() != null && p.getFabric().toLowerCase().contains(q)) {
                suggestions.add(p.getFabric() + " " + (p.getProductType().equals("SAREE") ? "Sarees" : "Dresses"));
            }
            if (suggestions.size() >= 8) break;
        }
        return new ArrayList<>(suggestions);
    }

    private int computeMatchScore(Product p, String fullQuery, String[] tokens) {
        StringBuilder searchable = new StringBuilder();
        searchable.append(safe(p.getName())).append(" ")
                  .append(safe(p.getFabric())).append(" ")
                  .append(safe(p.getOccasion())).append(" ")
                  .append(safe(p.getCategory() != null ? p.getCategory().getName() : "")).append(" ");
        for (Variant v : p.getVariants()) {
            searchable.append(safe(v.getSku())).append(" ").append(safe(v.getColour())).append(" ");
        }
        String haystack = searchable.toString().toLowerCase();

        if (haystack.contains(fullQuery)) return 100;

        int matchedTokens = 0;
        String[] hayWords = haystack.split("\\s+");
        for (String token : tokens) {
            if (token.length() < 2) continue;
            if (haystack.contains(token)) {
                matchedTokens += 2;
            } else if (hasFuzzyWordMatch(token, hayWords)) {
                matchedTokens += 1;
            }
        }
        return matchedTokens > 0 ? matchedTokens * 15 : 0;
    }

    private boolean hasFuzzyWordMatch(String token, String[] words) {
        int maxDist = token.length() <= 4 ? 1 : 2;
        for (String w : words) {
            if (Math.abs(w.length() - token.length()) <= maxDist && levenshtein(token, w) <= maxDist) {
                return true;
            }
        }
        return false;
    }

    private int levenshtein(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return dp[a.length()][b.length()];
    }

    private String safe(String s) { return s == null ? "" : s; }

    private record ScoredProduct(Product product, int score) {}
}
