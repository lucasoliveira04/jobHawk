package com.ijobhawk.jobhawk.model;

public record SearchJobResponseDto(
        String title,
        String company,
        String location,
        String salary,
        String jobType,
        String description
) {
}
