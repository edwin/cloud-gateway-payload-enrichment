package com.edw.filter;

import com.edw.service.JsonTransformationService;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.List;

/**
 * <pre>
 *  com.edw.filter.RequestBodyTransformationFilter
 * </pre>
 *
 * @author Muhammad Edwin < edwin at redhat dot com >
 * 09 Nov 2025 21:25
 */
@Component
public class RequestBodyTransformationFilter extends AbstractGatewayFilterFactory<RequestBodyTransformationFilter.Config> {

    private final JsonTransformationService transformationService;

    public RequestBodyTransformationFilter(JsonTransformationService transformationService) {
        super(Config.class);
        this.transformationService = transformationService;
    }

    @Override
    public List<String> shortcutFieldOrder() {
        return Collections.emptyList();
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            // handle only POST and PUT requests
            if (request.getMethod() == null || (!request.getMethod().matches("POST|PUT"))) {
                return chain.filter(exchange);
            }

            return DataBufferUtils.join(exchange.getRequest().getBody())
                    .flatMap(dataBuffer -> {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];
                        dataBuffer.read(bytes);
                        DataBufferUtils.release(dataBuffer);

                        // Transform the request body
                        return transformationService.transformRequestBody(bytes)
                                .map(transformedBody -> {
                                    ServerHttpRequest mutatedRequest = getDecoratedRequest(exchange, transformedBody);
                                    return exchange.mutate().request(mutatedRequest).build();
                                })
                                .flatMap(chain::filter);
                    });
        };
    }

    private ServerHttpRequest getDecoratedRequest(ServerWebExchange exchange, byte[] transformedBody) {
        return new ServerHttpRequestDecorator(exchange.getRequest()) {
            @Override
            public Flux<DataBuffer> getBody() {
                if (transformedBody.length > 0) {
                    DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(transformedBody);
                    return Flux.just(buffer);
                }
                return Flux.empty();
            }
        };
    }

    public static class Config {
    }
}