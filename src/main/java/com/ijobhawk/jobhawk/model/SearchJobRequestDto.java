package com.ijobhawk.jobhawk.model;

public record SearchJobRequestDto(
        String title,
        String cargo,
        String location,
        String experience,
        String salary,
        String jobType,
        WhatSiteSearchJobDto siteSearchJobDto,
        BrowserConfigDto browserConfigDto
) {
}
