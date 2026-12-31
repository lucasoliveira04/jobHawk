package com.ijobhawk.jobhawk.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SearchJobRequestDto(
        String title,
        String cargo,
        String location,
        String description,
        String company,
        String experience,
        String salary,
        String jobType,
        @NotNull(message = "Informe o siteSearchJobDto")
        @Valid
        WhatSiteSearchJobDto siteSearchJobDto,
        BrowserConfigDto browserConfigDto,
        @Min(0) @Max(50)
        Integer minVagas,
        @Min(1) @Max(50)
        Integer maxVagas,
        @Min(1000) @Max(20000)
        Integer maxChars
) {
}
