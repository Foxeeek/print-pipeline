package com.foxeek.printpipeline.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StatsCalculatorTest {

    StatsCalculator statsCalculator = new StatsCalculator();

    @ParameterizedTest
    @CsvSource({
            "1,200,0.50",
            "2,3,66.67",
            "1,800,0.13",
            "3,2,150.00",
            "1,0,0.00",
            "0,100,0.00",
            "1,3,33.33"
    })
    void conversionPercentTest(int sales, int views, BigDecimal expected){
        assertEquals(expected,statsCalculator.conversionPercent(sales,views));
    }

    @Test
    void zeroViewsGivesZero(){
        assertEquals(new BigDecimal("0.00"),statsCalculator.conversionPercent(0,0));
    }
}
