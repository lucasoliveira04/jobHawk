package com.ijobhawk.jobhawk.config.scraper;

import com.ijobhawk.jobhawk.config.properties.PlaywrightProperties;
import com.ijobhawk.jobhawk.model.BrowserConfigDto;
import com.ijobhawk.jobhawk.model.WhatSiteSearchJobDto;
import com.ijobhawk.jobhawk.service.CookieService;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JobPageScraper {

    private final Playwright playwright;
    private final PlaywrightProperties playwrightProperties;
    private final CookieService cookieService;

    // playwright não é thread-safe, então precisa ser sincronizado para evitar problemas de concorrência
    public synchronized String scrape(WhatSiteSearchJobDto site, BrowserConfigDto config) {

        boolean headless = config != null && config.headless() != null
                ? config.headless() : playwrightProperties.headless();
        double slowMo = config != null && config.slowMoMs() != null
                ? config.slowMoMs() : playwrightProperties.slowMoMs();
        double timeout = config != null && config.timeoutMs() != null
                ? config.timeoutMs() : playwrightProperties.timeoutMs();

        try (Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(slowMo));
             BrowserContext context = browser.newContext()) {

            context.setDefaultTimeout(timeout);
            Optional<Cookie> cookie = cookieService.criarCookieDeSessao(site);
            cookie.ifPresent(c -> context.addCookies(List.of(c)));

            Page page = context.newPage();
            page.navigate(site.link());
            page.waitForTimeout(2000);

            return page.locator("body").innerText();
        }
    }
}
