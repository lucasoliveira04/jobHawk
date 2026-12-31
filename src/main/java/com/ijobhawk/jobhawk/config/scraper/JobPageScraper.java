package com.ijobhawk.jobhawk.config.scraper;

import com.ijobhawk.jobhawk.config.properties.PlaywrightProperties;
import com.ijobhawk.jobhawk.model.BrowserConfigDto;
import com.ijobhawk.jobhawk.model.WhatSiteSearchJobDto;
import com.ijobhawk.jobhawk.service.cookie.CookieService;
import com.microsoft.playwright.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobPageScraper {

    private static final Pattern CURRENT_JOB_ID = Pattern.compile("currentJobId=(\\d+)");

    private final Playwright playwright;
    private final PlaywrightProperties playwrightProperties;
    private final CookieService cookieService;
    // playwright não é thread-safe, então precisa ser sincronizado para evitar problemas de concorrência
    public synchronized String scrape(WhatSiteSearchJobDto site, BrowserConfigDto config) {
        return comPagina(site, config, page -> {
            abrir(page, site.link());
            // escreve o href ao lado de cada link, para ele sobreviver ao innerText
            page.evaluate("() => document.querySelectorAll('a[href]').forEach(a => {"
                    + " if (/job|vaga/i.test(a.href)) a.append(' [URL: ' + a.href + ']'); })");
            return page.locator("body").innerText();
        });
    }

    public record DetalheVaga(String url, String texto) {
    }

    public synchronized Map<String, DetalheVaga> scrapeDetalhes(
            WhatSiteSearchJobDto site, BrowserConfigDto config, List<String> titulos) {

        return comPagina(site, config, page -> {
            Map<String, DetalheVaga> detalhes = new HashMap<>();
            for (String titulo : titulos) {
                try {
                    abrir(page, site.link());
                    String antes = page.url();
                    page.getByText(titulo).first().click(new Locator.ClickOptions().setTimeout(5000));
                    page.waitForTimeout(2000);
                    String link = linkDaVaga(antes, page.url());
                    if (link == null) {
                        log.warn("m=clique nao revelou o link da vaga, titulo={}", titulo);
                        continue;
                    }
                    // lê a página da própria vaga: o painel da busca pode ainda mostrar a anterior
                    abrir(page, link);
                    detalhes.put(titulo, new DetalheVaga(link, page.locator("body").innerText()));
                } catch (PlaywrightException e) {
                    log.warn("m=falha ao abrir vaga, titulo={}", titulo, e);
                }
            }
            return detalhes;
        });
    }

    private static String linkDaVaga(String antes, String depois) {
        Matcher m = CURRENT_JOB_ID.matcher(depois);
        if (m.find()) {
            return "https://www.linkedin.com/jobs/view/" + m.group(1) + "/";
        }
        return depois.equals(antes) ? null : depois;
    }

    private static void abrir(Page page, String url) {
        page.navigate(url);
        page.waitForTimeout(2000);
    }
    private <T> T comPagina(WhatSiteSearchJobDto site, BrowserConfigDto config, Function<Page, T> acao) {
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
            cookieService.criarCookieDeSessao(site).ifPresent(c -> context.addCookies(List.of(c)));
            return acao.apply(context.newPage());
        }
    }
}
