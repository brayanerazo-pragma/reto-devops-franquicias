package com.pragma.franquicias.api.product;

public final class ProductRoutes {

    private ProductRoutes() {
    }

    @SuppressWarnings("java:S1075")
    public static final String PRODUCT_PATH = "/api/v1/branches/{branchId}/products";
    @SuppressWarnings("java:S1075")
    public static final String DELETE_PRODUCT_PATH = "/api/v1/branches/{branchId}/products/{productId}";
    @SuppressWarnings("java:S1075")
    public static final String TOP_STOCK_PRODUCTS_PATH = "/api/v1/franchises/{franchiseId}/top-stock-products";
    @SuppressWarnings("java:S1075")
    public static final String UPDATE_PRODUCT_STOCK_PATH = "/api/v1/branches/{branchId}/products/{productId}/stock";
}
