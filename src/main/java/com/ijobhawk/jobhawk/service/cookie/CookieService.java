package com.ijobhawk.jobhawk.service.cookie;

import com.ijobhawk.jobhawk.model.WhatSiteSearchJobDto;
import com.microsoft.playwright.options.Cookie;

import java.util.Optional;

public interface CookieService {
    Optional<Cookie> criarCookieDeSessao(WhatSiteSearchJobDto site);
}
