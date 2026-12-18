package com.ahaancollection.integration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface CourierService {
    RateQuote calculateRate(String pincode, int weightGrams, BigDecimal orderValue);
    ShipmentLabel createShipment(String orderNumber, String destinationPincode, int weightGrams);

    record RateQuote(String courierName, BigDecimal fee, int estimatedDays) {}
    record ShipmentLabel(String courierName, String trackingNumber, String trackingUrl, String labelUrl, LocalDateTime pickupScheduledAt) {}
}
