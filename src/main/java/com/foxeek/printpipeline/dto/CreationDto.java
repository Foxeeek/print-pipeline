package com.foxeek.printpipeline.dto;

public record CreationDto(
        String identifier,
        String name,
        String slug,
        int viewsCount,
        MoneyDto price)
{

    public CreationDto {
        if (price == null){
            price = new MoneyDto(0,"EUR");
        }
    }
}
