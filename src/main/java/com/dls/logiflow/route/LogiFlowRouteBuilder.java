package com.dls.logiflow.route;

import com.dls.logiflow.model.ShipmentRequest;
import com.dls.logiflow.service.ShipmentService;
import lombok.AllArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LogiFlowRouteBuilder extends RouteBuilder {

    private final ShipmentService shipmentService;

    @Override
    public void configure() throws Exception {
        errorHandler(deadLetterChannel("kafka:dead-letter-topic?brokers=localhost:9092")
                .log("Error processing message: ${exception.message}")
                .useOriginalMessage());

        from("kafka:mobile-orders?brokers=localhost:9092&groupId=logiflow-group")
                .routeId("Order-Ingestion-Route")
                .log("Incoming Message: ${body}")
                .unmarshal().json(JsonLibrary.Jackson, ShipmentRequest.class)
                .bean(shipmentService, "processShipment")
                .log("Saving Shipment Entity for Order ID: ${body.orderId}")
                .to("jpa:com.dls.logiflow.entity.ShipmentEntity")
                .log("Successfully saved to Database. ID: ${body.id}");
    }
}
