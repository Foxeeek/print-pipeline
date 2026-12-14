package com.foxeek.printpipeline.entity;


import jakarta.persistence.*;

@Entity
public class Creation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String cultsId;

    private String name;
    private String slug;
    private int viewsCount;
    private int priceCents;
    private String currency;


    protected Creation() {
    }

    public Creation(String cultsId,String name, String slug, int viewsCount, int priceCents, String currency) {
        this.cultsId = cultsId;
        this.name = name;
        this.slug = slug;
        this.viewsCount = viewsCount;
        this.priceCents = priceCents;
        this.currency = currency;
    }

    public String getCultsId() {
        return cultsId;
    }

    public String getCurrency() {
        return currency;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPriceCents() {
        return priceCents;
    }

    public String getSlug() {
        return slug;
    }

    public int getViewsCount() {
        return viewsCount;
    }
}
