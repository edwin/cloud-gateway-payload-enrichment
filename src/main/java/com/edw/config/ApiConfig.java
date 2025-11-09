package com.edw.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.hc.core5.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.factory.rewrite.RewriteFunction;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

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

    @Value("${backend.uri:http://localhost:8089/}")
    private String backendUri;

    /**
     * define the routes for the API.
     * it converts this json
     * <pre>
     *     {"firstname":"Ryoko", "lastname":"Hirosue", "id":29,"gender":"F"}
     * </pre>
     *
     * into this
     * <pre>
     *     {"firstname":"Xxx", "lastname":"Hirosue", "id":29,"gender":"F"}
     * </pre>
     *
     * @param builder
     * @return
     */
    @Bean
    public RouteLocator apiRoutes(RouteLocatorBuilder builder) {

        RewriteFunction<JsonNode, JsonNode> jsonNodeReplacementFunction = (exchange, originalBody) -> {
            if (originalBody.isObject()) {
                ObjectNode modifiableNode = (ObjectNode) originalBody;
                // Check if the "firstname" field exists
                if (modifiableNode.has("firstname")) {
                    modifiableNode.put("firstname", "Xxx");
                }
                return Mono.just(modifiableNode);
            }
            return Mono.just(originalBody);
        };

        return builder.routes()
                .route("api-route", r -> r.path("/api/**")
                        .and().method(HttpMethod.POST, HttpMethod.PUT) // make sure it works only for POST and PUT
                        .filters(f -> f.modifyRequestBody(
                                JsonNode.class, // input type is JsonNode class
                                JsonNode.class, // output type is JsonNode class
                                jsonNodeReplacementFunction)
                            .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*")
                            .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, PUT, DELETE, OPTIONS")
                            .addResponseHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "*"))
                        .uri(backendUri))
                .build();
    }

}
