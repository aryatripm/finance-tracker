package com.financetracker.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request0, HttpServletResponse response0, FilterChain filterChain) throws ServletException, IOException {
        ContentCachingRequestWrapper request = new ContentCachingRequestWrapper(request0);
        ContentCachingResponseWrapper response = new ContentCachingResponseWrapper(response0);

        long start = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("requestUri", request.getRequestURI());
        MDC.put("method", request.getMethod());

        try {
            log.info("Incoming request: {} {}", request.getMethod(), request.getRequestURI());
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            log.error("Request processing error: {}", ex.getMessage(), ex);
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - start;
            int status = response.getStatus();

            // attempt to read request body (may be empty)
            String requestBody = "";
            byte[] reqContent = request.getContentAsByteArray();
            if (reqContent.length > 0 && !request.getRequestURI().contains("login")) {
                requestBody = new String(reqContent, StandardCharsets.UTF_8);
            }

            // attempt to read response body (skip for binary/file responses)
            String responseBody = "";
            if (shouldLogResponseBody(response)) {
                byte[] respContent = response.getContentAsByteArray();
                if (respContent.length > 0) {
                    responseBody = new String(respContent, StandardCharsets.UTF_8);
                }
            } else {
                responseBody = "[response body omitted: binary or attachment]";
            }

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String principal = (auth != null && auth.getName() != null) ? auth.getName() : "anonymous";

            log.info("Completed request [{}] {} {} -> status={} principal={} duration={}ms requestBody={} responseBody={}",
                    requestId, request.getMethod(), request.getRequestURI(), status, principal, duration,
                    sanitizeForLog(requestBody), sanitizeForLog(responseBody));

            // copy response body back to original response
            response.copyBodyToResponse();
            MDC.clear();
        }
    }

    /**
     * Determine whether it's safe/meaningful to log the response body. We skip logging
     * for image/* responses and common file/attachment content types or when
     * Content-Disposition indicates an attachment to avoid huge/binary logs and
     * leaking file contents.
     */
    private boolean shouldLogResponseBody(ContentCachingResponseWrapper response) {
        try {
            String contentType = response.getContentType();
            if (contentType != null) {
                String ct = contentType.toLowerCase();
                if (ct.startsWith("image/")) return false;
                if (ct.contains("application/pdf")) return false;
                if (ct.equals("application/octet-stream")) return false;
                // common office / zip containers — treat as binary
                if (ct.contains("vnd.openxmlformats") || ct.contains("msword") || ct.contains("zip")) return false;
            }

            String contentDisposition = response.getHeader("Content-Disposition");
            if (contentDisposition != null && contentDisposition.toLowerCase().contains("attachment")) return false;

            return true;
        } catch (Exception ex) {
            // In case of any unexpected issue, avoid reading body to be safe
            log.debug("Failed to determine response content type for logging, omitting body: {}", ex.getMessage());
            return false;
        }
    }

    private String sanitizeForLog(String body) {
        if (body == null || body.isBlank()) return "";
        // truncate to avoid huge logs
        int max = 2000;
        return body.length() > max ? body.substring(0, max) + "...(truncated)" : body;
    }
}
