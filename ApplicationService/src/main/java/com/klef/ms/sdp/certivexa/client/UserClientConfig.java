package com.klef.ms.sdp.certivexa.client;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.RequestInterceptor;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class UserClientConfig {

    @Bean
    public RequestInterceptor userRequestInterceptor() {

        return requestTemplate -> {

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();

            if (attributes != null) {

                HttpServletRequest request = attributes.getRequest();

                String authorizationHeader =
                        request.getHeader("Authorization");

                if (authorizationHeader != null) {
                    requestTemplate.header(
                            "Authorization",
                            authorizationHeader);
                }
            }
        };
    }
}