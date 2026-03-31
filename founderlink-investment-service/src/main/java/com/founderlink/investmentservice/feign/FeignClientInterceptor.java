package com.founderlink.investmentservice.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.stereotype.Component;

/**
 * Injects internal service-identity headers into every outgoing Feign call.
 * Without this, the Startup Service's HeaderAuthFilter rejects the call with 403
 * because there is no X-Authenticated-User / X-User-Role coming from the gateway.
 */
@Component
public class FeignClientInterceptor implements RequestInterceptor {

    private static final String SERVICE_USER  = "investment-service@internal";
    private static final String SERVICE_ROLE  = "ROLE_ADMIN";

    @Override
    public void apply(RequestTemplate template) {
        template.header("X-Authenticated-User", SERVICE_USER);
        template.header("X-User-Role", SERVICE_ROLE);
    }
}
