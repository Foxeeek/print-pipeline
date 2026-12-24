package com.foxeek.printpipeline.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class StatsCalculator {

    public BigDecimal conversionPercent(int salesCount, int viewsCount){
        if (viewsCount == 0){
            return new BigDecimal("0.00");
        }
        return BigDecimal.valueOf(salesCount).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(viewsCount),2,RoundingMode.HALF_UP);
    }
}
