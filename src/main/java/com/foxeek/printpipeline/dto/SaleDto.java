package com.foxeek.printpipeline.dto;

import java.time.OffsetDateTime;

public record SaleDto (
        String id,
        OffsetDateTime createdAt,
        SaleCreationDto creation,
        MoneyDto income,
        MoneyDto totalTaxed
){}
