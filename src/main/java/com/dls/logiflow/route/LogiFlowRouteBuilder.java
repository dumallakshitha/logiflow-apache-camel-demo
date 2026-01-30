package com.dls.logiflow.route;

import com.dls.logiflow.model.LegacyOrderCsv;
import com.dls.logiflow.model.PriceQuote;
import com.dls.logiflow.model.ShipmentRequest;
import com.dls.logiflow.service.AggregationStrategies;
import com.dls.logiflow.service.ShipmentService;
import lombok.AllArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.dataformat.BindyType;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.apache.camel.support.processor.idempotent.MemoryIdempotentRepository;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class LogiFlowRouteBuilder extends RouteBuilder {

    private final ShipmentService shipmentService;

    @Override
    public void configure() throws Exception {

        restConfiguration().component("servlet").host("localhost").port(8080);

        errorHandler(deadLetterChannel("kafka:dead-letter-topic?brokers=localhost:9092")
                .log("Error processing message: ${exception.message}")
                .useOriginalMessage());

        // INPUT ROUTE A: KAFKA
        from("kafka:mobile-orders?brokers=localhost:9092&groupId=logiflow-group")
                .routeId("Ingest-Kafka")
                .to("micrometer:counter:orders_received_kafka")
                .unmarshal().json(JsonLibrary.Jackson, ShipmentRequest.class)
                .to("direct:process-order-logic");

        // INPUT ROUTE B: FILE
        from("file:data/inbox?delay=10000&move=.done")
                .routeId("Ingest-File-CSV")
                .log("Found CSV batchfile: ${header.CamelFileName}")
                .split(body().tokenize("\n"))
                .streaming()
                .unmarshal().bindy(BindyType.Csv, LegacyOrderCsv.class)
                .process(exchange -> {
                    LegacyOrderCsv csv = exchange.getIn().getBody(LegacyOrderCsv.class);
                    ShipmentRequest request = new ShipmentRequest();
                    request.setOrderId(csv.getOrderId());
                    request.setSourceSystem("LEGACY_CSV");

                    exchange.getIn().setBody(request);
                })
                .to("direct:process-order-logic")
                .end();

        from("direct:process-order-logic")
                .routeId("Core-Logic")
                .idempotentConsumer(simple("${body.orderId}"),
                        MemoryIdempotentRepository.memoryIdempotentRepository(1000)
                )
                .skipDuplicate(true)
                .log("Processing Order: ${body.orderId}")
                .enrich("direct:get-best-price", new AggregationStrategies.OrderEnrichmentStrategy())
                .to("micrometer:timer:db_save_latency?action=start")
                .bean(shipmentService, "processShipment")
                .to("jpa:com.logiflow.entity.ShipmentEntity")
                .to("micrometer:timer:db_save_latency?action=stop")
                .log("Order ${body.orderId} Saved successfully");

        from("direct:get-best-price")
                .routeId("Pricing-Engine")
                .circuitBreaker()
                .resilience4jConfiguration().timeoutDuration(2000).end()
                .to("direct:run-multicast")
                .onFallback()
                    .log("Pricing APIs down. Using fallback.")
                    .transform().constant(new PriceQuote("FALLBACK", 50.00))
                .end();

        from("direct:run-multicast")
                .routeId("Pricing-Multicast-Logic")
                .multicast(new AggregationStrategies.LowestQuoteStrategy())
                .parallelProcessing()
                .to("direct:call-fast-courier")
                .to("direct:call-cheap-logistics")
                .end();

        from("direct:call-fast-courier")
                .to("http://localhost:8080/api/fast-courier?bridgeEndpoint=true")
                .unmarshal().json(JsonLibrary.Jackson, PriceQuote.class);

        from("direct:call-cheap-logistics")
                .to("http://localhost:8080/api/cheap-logistics?bridgeEndpoint=true")
                .unmarshal().json(JsonLibrary.Jackson, PriceQuote.class);

        rest("/api")
                .get("/fast-courier").to("direct:mockFast")
                .get("/cheap-logistics").to("direct:mockCheap");

        from("direct:mockFast")
                .transform().constant("{\"providerName\":\"FastCourier\", \"price\": 25.00}");

        from("direct:mockCheap")
                .delayer(100)
                .transform().constant("{\"providerName\":\"CheapLogistics\", \"price\": 18.50}");
    }
}
