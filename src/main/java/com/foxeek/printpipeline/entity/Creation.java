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

    public Creation(String cultsId, CreationDetails details) {
        this.cultsId = cultsId;
        apply(details);
    }

    public void updateFrom(CreationDetails details) {
        apply(details);
    }

    private void apply(CreationDetails details){
        this.name = details.name();
        this.slug = details.slug();
        this.viewsCount = details.viewsCount();
        this.priceCents = details.priceCents();
        this.currency = details.currency();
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
