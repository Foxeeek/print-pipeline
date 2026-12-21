package com.foxeek.printpipeline.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String cultsSaleId;

    private Instant createdAt;
    private String cultsCreationId;
    private int incomeCents;
    private int totalTaxedCents;
    private String currency;


    protected Sale() {
    }

    public Sale(String cultsSaleId, SaleDetails details) {
        this.cultsSaleId = cultsSaleId;
        apply(details);
    }

    private void apply(SaleDetails details){
        this.createdAt = details.createdAt();
        this.cultsCreationId = details.cultsCreationId();
        this.incomeCents = details.incomeCents();
        this.totalTaxedCents = details.totalTaxedCents();
        this.currency = details.currency();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getCultsCreationId() {
        return cultsCreationId;
    }

    public String getCultsSaleId() {
        return cultsSaleId;
    }

    public Long getId() {
        return id;
    }

    public String getCurrency() {
        return currency;
    }

    public int getIncomeCents() {
        return incomeCents;
    }

    public int getTotalTaxedCents() {
        return totalTaxedCents;
    }
}
