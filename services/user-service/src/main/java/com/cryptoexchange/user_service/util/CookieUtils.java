package com.cryptoexchange.user_service.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CookieUtils {

    @Value("${app.cookie.secure:true}")
    private boolean secure;


    public void addRefreshTokenCookie(HttpServletResponse response,
                                      String refreshToken,
                                      long expirationSeconds) {

        Cookie cookie = new Cookie("refreshToken", refreshToken);

        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath("/");
        cookie.setMaxAge((int) expirationSeconds);

        response.addCookie(cookie);

        log.debug("Refresh token cookie set");
    }

     public void deleteRefreshTokenCookie(HttpServletResponse response) {

        Cookie cookie = new Cookie("refreshToken", null);

        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);

        log.debug("Refresh token cookie deleted");
    }
}