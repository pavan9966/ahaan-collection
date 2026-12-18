package com.ahaancollection.controller;

import com.ahaancollection.service.SearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public ResponseEntity<?> search(@RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(searchService.search(q));
    }

    @GetMapping("/suggest")
    public ResponseEntity<?> suggest(@RequestParam(defaultValue = "") String q) {
        return ResponseEntity.ok(searchService.autoSuggest(q));
    }
}
