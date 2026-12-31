package com.ijobhawk.jobhawk.config.scraper;

import com.ijobhawk.jobhawk.config.properties.PlaywrightProperties;
import com.ijobhawk.jobhawk.model.BrowserConfigDto;
import com.ijobhawk.jobhawk.model.WhatSiteSearchJobDto;
import com.microsoft.playwright.*;
import com.microsoft.playwright.options.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JobPageScraper {

    private final Playwright playwright;
    private final PlaywrightProperties playwrightProperties;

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
            adicionarCookieDeSessao(context, site);

            Page page = context.newPage();
            page.navigate(site.link());
            page.waitForTimeout(2000);

            return page.locator("body").innerText();
        }
    }

    private static void adicionarCookieDeSessao(BrowserContext context, WhatSiteSearchJobDto site) {
        if (site.cookieSessionId() == null || site.cookieSessionId().isBlank()) {
            return;
        }

        URI uri = URI.create(site.link());
        // usa a raiz do site para o cookie valer em todas as páginas, não só no caminho do link
        String raizDoSite = uri.getScheme() + "://" + uri.getAuthority() + "/";

        context.addCookies(List.of(
                new Cookie(nomeDoCookie(site, uri.getHost()), site.cookieSessionId())
                        .setUrl(raizDoSite)
                        .setHttpOnly(true)));
    }

    private static String nomeDoCookie(WhatSiteSearchJobDto site, String host) {
        if (site.cookieName() != null && !site.cookieName().isBlank()) {
            return site.cookieName();
        }
        if (host != null && (host.equals("linkedin.com") || host.endsWith(".linkedin.com"))) {
            return "li_at";
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Informe o cookieName junto com o cookieSessionId");
    }
}
