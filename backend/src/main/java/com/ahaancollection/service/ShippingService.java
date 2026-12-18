package com.ahaancollection.service;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.ServiceablePincode;
import com.ahaancollection.entity.ShippingRule;
import com.ahaancollection.repository.ServiceablePincodeRepository;
import com.ahaancollection.repository.ShippingRuleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Service
public class ShippingService {

    private final ServiceablePincodeRepository pincodeRepo;
    private final ShippingRuleRepository ruleRepo;
    private final AppProperties props;

    public ShippingService(ServiceablePincodeRepository pincodeRepo, ShippingRuleRepository ruleRepo, AppProperties props) {
        this.pincodeRepo = pincodeRepo;
        this.ruleRepo = ruleRepo;
        this.props = props;
    }

    public Map<String, Object> checkPincode(String pincode, BigDecimal orderValue) {
        String cleanPin = pincode == null ? "" : pincode.trim();
        if (!cleanPin.matches("\\d{6}")) {
            return Map.of(
                    "pincode", cleanPin,
                    "serviceable", false,
                    "codAvailable", false,
                    "message", "Please enter a valid 6-digit pincode."
            );
        }

        ServiceablePincode sp = pincodeRepo.findById(cleanPin).orElse(null);
        if (sp != null && !sp.isServiceable()) {
            return Map.of(
                    "pincode", cleanPin,
                    "serviceable", false,
                    "codAvailable", false,
                    "message", "Sorry, delivery is currently unavailable for pincode " + cleanPin
            );
        }

        String city = sp != null ? sp.getCity() : "India";
        String state = sp != null ? sp.getState() : "National";
        String zone = sp != null ? sp.getZone() : "NATIONAL";
        int estimatedDays = sp != null ? sp.getEstimatedDays() : 4;
        boolean pinCod = sp == null || sp.isCodAvailable();

        boolean codAllowed = props.getCod().isEnabled()
                && pinCod
                && (orderValue == null || orderValue.compareTo(props.getCod().getMaxOrderValue()) <= 0);

        LocalDate eta = LocalDate.now().plusDays(estimatedDays);
        return Map.of(
                "pincode", cleanPin,
                "city", city,
                "state", state,
                "zone", zone,
                "serviceable", true,
                "codAvailable", codAllowed,
                "codFee", props.getCod().getFee(),
                "estimatedDays", estimatedDays,
                "estimatedDeliveryDate", eta.toString(),
                "message", "Delivery by " + eta + (sp != null ? " to " + city + ", " + state : " (All-India Standard)")
        );
    }

    public BigDecimal calculateShippingFee(String pincode, int weightGrams, BigDecimal orderValue) {
        ServiceablePincode sp = pincodeRepo.findById(pincode.trim()).orElse(null);
        String zone = sp != null ? sp.getZone() : "ALL";

        for (ShippingRule rule : ruleRepo.findByActiveTrue()) {
            boolean zoneMatch = "ALL".equalsIgnoreCase(rule.getZone()) || rule.getZone().equalsIgnoreCase(zone);
            boolean weightMatch = weightGrams >= rule.getMinWeightGrams() && weightGrams <= rule.getMaxWeightGrams();
            if (zoneMatch && weightMatch && orderValue.compareTo(rule.getMinOrderValue()) >= 0) {
                if (orderValue.compareTo(rule.getFreeShippingThreshold()) >= 0) {
                    return BigDecimal.ZERO;
                }
                return rule.getShippingFee();
            }
        }
        return orderValue.compareTo(props.getShipping().getFreeShippingThreshold()) >= 0
                ? BigDecimal.ZERO : props.getShipping().getDefaultFee();
    }
}
