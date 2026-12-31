package com.ijobhawk.jobhawk.model;

public record WhatSiteSearchJobDto(
        String link,

        // opcionais: só para sites que exigem login
        String cookieName,
        String cookieSessionId
) {
}
