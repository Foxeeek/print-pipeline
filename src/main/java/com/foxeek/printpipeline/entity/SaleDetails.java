package com.foxeek.printpipeline.entity;

import java.time.Instant;

public record SaleDetails(Instant createdAt, String cultsCreationId, int incomeCents, int totalTaxedCents, String currency) {
}
