package com.dls.logiflow.model;

import lombok.Data;
import org.apache.camel.dataformat.bindy.annotation.CsvRecord;
import org.apache.camel.dataformat.bindy.annotation.DataField;

@Data
@CsvRecord(separator = ",", skipFirstLine = true)
public class LegacyOrderCsv {

    @DataField(pos = 1)
    private String orderId;

    @DataField(pos = 2)
    private String city;

    @DataField(pos = 3)
    private String country;

    @DataField(pos = 4)
    private double weight;
}
