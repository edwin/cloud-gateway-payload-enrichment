package com.edw.config;

import com.edw.filter.RequestBodyTransformationFilter;
import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <pre>
 *  com.edw.config.ApiConfig
 * </pre>
 *
 * @author Muhammad Edwin < edwin at redhat dot com >
 * 09 Nov 2025 21:03
 */
@Configuration
public class ApiConfig {

    private final RequestBodyTransformationFilter requestBodyTransformationFilter;

    public ApiConfig(RequestBodyTransformationFilter requestBodyTransformationFilter) {
        this.requestBodyTransformationFilter = requestBodyTransformationFilter;
    }

    @Bean
    public RouteLocator apiRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("api-route", r -> r.path("/api/**")
                        .filters(f -> f.stripPrefix(1)
                                .filter(requestBodyTransformationFilter.apply(new RequestBodyTransformationFilter.Config()))
                                .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*")
                                .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, PUT, DELETE, OPTIONS")
                                .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "*"))
                        .uri("http://localhost:8089/"))
                .build();
    }

}
