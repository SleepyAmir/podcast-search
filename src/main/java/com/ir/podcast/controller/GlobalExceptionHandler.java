package com.ir.podcast.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientResponseException;
import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handle(Exception ex) {
        log.error("Unhandled request failure", ex);
        int status = ex instanceof RestClientResponseException response ? response.getStatusCode().value() : HttpStatus.INTERNAL_SERVER_ERROR.value();
        String details = "";
        if (ex instanceof RestClientResponseException response) {
            details = "url=" + (response.getRequest() == null ? "unknown" : response.getRequest().getURI()) + ", status=" + response.getStatusCode() + ", body=" + response.getResponseBodyAsString();
        } else if (ex.getClass().getName().equals("org.springframework.web.reactive.function.client.WebClientResponseException")) {
            try {
                Object code=ex.getClass().getMethod("getStatusCode").invoke(ex);
                Object body=ex.getClass().getMethod("getResponseBodyAsString").invoke(ex);
                status=(int)code.getClass().getMethod("value").invoke(code);
                details="status="+code+", body="+body;
            } catch (ReflectiveOperationException reflectionError) { log.warn("Unable to extract WebClient upstream response",reflectionError); }
        } else if (ex instanceof org.jsoup.HttpStatusException jsoup) {
            status=jsoup.getStatusCode(); details="url="+jsoup.getUrl()+", status="+status;
        } else if (ex.getCause() != null) details = ex.getCause().getClass().getSimpleName() + ": " + ex.getCause().getMessage();
        String message = ex instanceof RestClientResponseException ? "درخواست سرویس بیرونی ناموفق بود؛ جزئیات در upstreamDetails آمده است." : (ex.getMessage() == null ? "خطای داخلی سرور" : ex.getMessage());
        return ResponseEntity.status(status).body(Map.of("status",status,"error",ex.getClass().getSimpleName(),"message",message,"upstreamDetails",details,"timestamp",Instant.now().toString()));
    }
}
