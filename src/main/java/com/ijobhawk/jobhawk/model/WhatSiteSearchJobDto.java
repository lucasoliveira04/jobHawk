package com.ijobhawk.jobhawk.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record WhatSiteSearchJobDto(
        @NotBlank(message = "Informe o link")
        @Pattern(regexp = "https?://.+", message = "O link deve começar com http:// ou https://")
        String link,

        // opcionais: só para sites que exigem login
        String cookieName,
        String cookieSessionId
) {
}
