package com.dls.logiflow.service;

import com.dls.logiflow.model.PriceQuote;
import com.dls.logiflow.model.ShipmentRequest;
import org.apache.camel.AggregationStrategy;
import org.apache.camel.Exchange;

public class AggregationStrategies {


    public static class LowestQuoteStrategy implements AggregationStrategy{

        @Override
        public Exchange aggregate(Exchange oldExchange, Exchange newExchange) {

            if(oldExchange == null){
                return newExchange;
            }

            PriceQuote oldQuote = oldExchange.getIn().getBody(PriceQuote.class);
            PriceQuote newQuote = newExchange.getIn().getBody(PriceQuote.class);

            if(newQuote.getPrice() < oldQuote.getPrice()){
                return newExchange;
            }else {
                return oldExchange;
            }
        }
    }

    public static class OrderEnrichmentStrategy implements AggregationStrategy{

        @Override
        public Exchange aggregate(Exchange original, Exchange resource) {
            ShipmentRequest order = original.getIn().getBody(ShipmentRequest.class);
            PriceQuote quote = resource.getIn().getBody(PriceQuote.class);
            order.setDeclaredValue(quote.getPrice());
            return original;
        }
    }

}
