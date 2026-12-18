package com.ahaancollection.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "serviceable_pincodes")
public class ServiceablePincode {
    @Id
    @Column(length = 10)
    private String pincode;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 30)
    private String zone = "NATIONAL";

    @Column(name = "cod_available", nullable = false)
    private boolean codAvailable = true;

    @Column(name = "estimated_days", nullable = false)
    private int estimatedDays = 4;

    @Column(nullable = false)
    private boolean serviceable = true;

    public String getPincode() { return pincode; }
    public void setPincode(String pincode) { this.pincode = pincode; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public boolean isCodAvailable() { return codAvailable; }
    public void setCodAvailable(boolean codAvailable) { this.codAvailable = codAvailable; }
    public int getEstimatedDays() { return estimatedDays; }
    public void setEstimatedDays(int estimatedDays) { this.estimatedDays = estimatedDays; }
    public boolean isServiceable() { return serviceable; }
    public void setServiceable(boolean serviceable) { this.serviceable = serviceable; }
}
