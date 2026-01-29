package com.dls.logiflow.service;

import com.dls.logiflow.constants.ShippingStatus;
import com.dls.logiflow.entity.ShipmentEntity;
import com.dls.logiflow.model.ShipmentRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ShipmentService {

    public ShipmentEntity processShipment(ShipmentRequest shipmentRequest){
        log.info("Processing shipment for Order ID: {}",shipmentRequest.getOrderId());

        ShipmentEntity shipment = new ShipmentEntity();
        shipment.setOrderId(shipmentRequest.getOrderId());
        shipment.setDeliveryCity(shipmentRequest.getDeliveryAddress().getCity());
        shipment.setDeliveryCountry(shipmentRequest.getDeliveryAddress().getCountry());

        double cost = calculateShippingCost(shipmentRequest);
        shipment.setShippingCost(cost);
        shipment.setStatus(ShippingStatus.PROCESSED.name());

        log.info("Shipment processed. calculated cost:{}", cost);
        return shipment;
    }

    private double calculateShippingCost(ShipmentRequest request){

        double baseRate = 10.0;
        if(request.getWeightKg() > 10){
            baseRate += 5;
        }
        if(!"SL".equalsIgnoreCase(request.getDeliveryAddress().getCountry())){
            baseRate *= 2.5;
        }
        if(request.isExpedited()){
            baseRate += 20.0;
        }
        return baseRate;
    }
}
