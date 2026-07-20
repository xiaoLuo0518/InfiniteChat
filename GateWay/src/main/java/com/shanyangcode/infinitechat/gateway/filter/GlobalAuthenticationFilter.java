package com.shanyangcode.infinitechat.gateway.filter;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class GlobalAuthenticationFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";
    private static final String REQUEST_SOURCE_HEADER = "X-Request-Source";
    private static final String REQUEST_SOURCE = "InfiniteChat-GateWay";
    private static final String BEARER_PREFIX = "Bearer ";

    private static final Set<String> WHITE_LIST = new HashSet<>(Arrays.asList(
            "/api/v1/user/register",
            "/api/v1/user/loginByPassword",
            "/api/v1/user/loginByCode",
            "/api/v1/user/common/sms",
            "/actuator/health"
    ));

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (HttpMethodSupport.isPreflight(exchange) || WHITE_LIST.contains(path) || path.startsWith("/api/v1/netty/")) {
            return chain.filter(withTrustedHeaders(exchange, null));
        }

        String authorization = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return unauthorized(exchange, "请先登录");
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            return unauthorized(exchange, "Token 不能为空");
        }

        // Sa-Token's Redis-backed DAO is synchronous. Run it away from the
        // Reactor HTTP event loop to avoid block()/blockFirst() failures.
        return Mono.fromCallable(() -> StpUtil.getLoginIdByToken(token))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(loginId -> {
                    if (loginId == null) {
                        return unauthorized(exchange, "登录已过期");
                    }
                    return chain.filter(withTrustedHeaders(exchange, loginId.toString()));
                })
                .onErrorResume(e -> unauthorized(exchange, "登录状态无效"));
    }

    private ServerWebExchange withTrustedHeaders(ServerWebExchange exchange, String userId) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(USER_ID_HEADER);
                    headers.remove(REQUEST_SOURCE_HEADER);
                    headers.set(REQUEST_SOURCE_HEADER, REQUEST_SOURCE);
                    if (userId != null) {
                        headers.set(USER_ID_HEADER, userId);
                    }
                })
                .build();
        return exchange.mutate().request(request).build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"code\":40101,\"message\":\"" + message + "\"}";
        DataBuffer buffer = exchange.getResponse().bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private static final class HttpMethodSupport {
        private static boolean isPreflight(ServerWebExchange exchange) {
            return exchange.getRequest().getMethod() != null
                    && "OPTIONS".equals(exchange.getRequest().getMethod().name());
        }
    }
}
