package com.ijobhawk.jobhawk.service.cookie;

import com.ijobhawk.jobhawk.model.WhatSiteSearchJobDto;
import com.microsoft.playwright.options.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.Optional;
@Service
@RequiredArgsConstructor
public class CookieServiceImpl implements CookieService {
    @Override
    public Optional<Cookie> criarCookieDeSessao(WhatSiteSearchJobDto site) {
        if (site.cookieSessionId() == null || site.cookieSessionId().isBlank()) {
            return Optional.empty();
        }

        URI uri = URI.create(site.link());
        String raizDoSite = uri.getScheme() + "://" + uri.getAuthority() + "/";

        return Optional.of(new Cookie(nomeDoCookie(site), site.cookieSessionId())
                .setUrl(raizDoSite)
                .setHttpOnly(true));
    }

    private static String nomeDoCookie(WhatSiteSearchJobDto site) {
        if (site.cookieName() == null || site.cookieName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o cookieName junto com o cookieSessionId");
        }
        return site.cookieName();
    }
}
