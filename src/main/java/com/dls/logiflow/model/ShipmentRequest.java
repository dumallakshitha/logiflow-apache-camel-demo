package com.dls.logiflow.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class ShipmentRequest implements Serializable {

    private String orderId;
    private String sourceSystem;
    private Address pickupAddress;
    private Address deliveryAddress;

    private double weightKg;
    private boolean expedited;
    private double declaredValue;
}
