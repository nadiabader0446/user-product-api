package com.nadiabader.user_product_api.logging;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;

public final class LogCtx {
    private LogCtx() {}

    public static String detailsStr() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return "anon";
        Object details = authentication.getDetails();
        if (details == null) return "anon";
        if (details instanceof WebAuthenticationDetails wad) {
            return "ip=" + wad.getRemoteAddress() + ", sessionId=" + wad.getSessionId();
        }

        return String.valueOf(details);
    }

    public static String nameOrAnon() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (authentication == null) ? "anon" : authentication.getName(); // username من الـJWT
    }
}
