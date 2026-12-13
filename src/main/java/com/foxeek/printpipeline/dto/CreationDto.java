package com.foxeek.printpipeline.dto;

public record CreationDto(
        String identifier,
        String name,
        String slug,
        int viewsCount,
        MoneyDto price)
{}
