package com.ecommerce.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RemoveWwwAuthenticateHeaderFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletResponseWrapper wrapper = new HttpServletResponseWrapper(res) {
            @Override
            public void setHeader(String name, String value) {
                if (name != null && name.equalsIgnoreCase("WWW-Authenticate")) {
                    return; // ignore
                }
                super.setHeader(name, value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (name != null && name.equalsIgnoreCase("WWW-Authenticate")) {
                    return; // ignore
                }
                super.addHeader(name, value);
            }
        };

        chain.doFilter(req, wrapper);
    }
}
