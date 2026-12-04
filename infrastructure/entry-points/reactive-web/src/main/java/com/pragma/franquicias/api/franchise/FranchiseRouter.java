package com.pragma.franquicias.api.franchise;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class FranchiseRouter {

    @Bean
    public RouterFunction<ServerResponse> franchiseRoutes(FranchiseHandler handler) {
        return route(POST(FranchiseRoutes.FRANCHISE_BASE_PATH), handler::create)
                .andRoute(GET(FranchiseRoutes.FRANCHISE_BASE_PATH + "/{franchiseId}/top-stock-products"), handler::topStockProducts);
    }
}
