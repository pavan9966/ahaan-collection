package com.ahaancollection.controller;

import com.ahaancollection.service.ShippingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/shipping")
public class ShippingController {

    private final ShippingService shippingService;

    public ShippingController(ShippingService shippingService) {
        this.shippingService = shippingService;
    }

    @GetMapping("/pincode/{pincode}")
    public ResponseEntity<?> checkPincode(
            @PathVariable String pincode,
            @RequestParam(required = false) BigDecimal orderValue
    ) {
        return ResponseEntity.ok(shippingService.checkPincode(pincode, orderValue));
    }
}
