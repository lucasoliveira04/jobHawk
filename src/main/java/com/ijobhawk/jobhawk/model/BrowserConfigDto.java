package com.ijobhawk.jobhawk.model;

public record BrowserConfigDto(
        Boolean headless,
        Double slowMoMs,
        Double timeoutMs
) {
}