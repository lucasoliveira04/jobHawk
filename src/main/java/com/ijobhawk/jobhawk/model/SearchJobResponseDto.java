package com.ijobhawk.jobhawk.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchJobResponseDto(
        String title,
        String company,
        String location,
        String salary,
        String jobType,
        String description
) {
}
