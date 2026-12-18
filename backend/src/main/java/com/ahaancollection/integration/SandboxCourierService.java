package com.ahaancollection.integration;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class SandboxCourierService implements CourierService {

    @Override
    public RateQuote calculateRate(String pincode, int weightGrams, BigDecimal orderValue) {
        BigDecimal base = weightGrams > 1000 ? new BigDecimal("129.00") : new BigDecimal("99.00");
        return new RateQuote("Delhivery Surface", base, 4);
    }

    @Override
    public ShipmentLabel createShipment(String orderNumber, String destinationPincode, int weightGrams) {
        String tracking = "VAS" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        return new ShipmentLabel(
                "Delhivery Express",
                tracking,
                "https://www.delhivery.com/track/package/" + tracking,
                "/api/orders/" + orderNumber + "/shipping-label",
                LocalDateTime.now().plusDays(1).withHour(11).withMinute(0)
        );
    }
}
