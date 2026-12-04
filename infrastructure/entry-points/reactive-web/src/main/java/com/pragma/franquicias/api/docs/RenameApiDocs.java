package com.pragma.franquicias.api.docs;

import static com.pragma.franquicias.api.docs.OpenApiSupport.componentsWithErrorSchema;
import static com.pragma.franquicias.api.docs.OpenApiSupport.error;
import static com.pragma.franquicias.api.docs.OpenApiSupport.jsonContent;
import static com.pragma.franquicias.api.docs.OpenApiSupport.mergePath;
import static com.pragma.franquicias.api.docs.OpenApiSupport.response;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.UUIDSchema;
import io.swagger.v3.oas.models.parameters.PathParameter;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponses;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// The router stays free of documentation annotations: the OpenAPI description of the three renames lives here.
// The response schemas (FranchiseResponse, BranchResponse, ProductResponse) are registered by the documentation of
// the endpoints that create those resources.
@Configuration
public class RenameApiDocs {

    private static final String FRANCHISE_UID = "3f2b8c1e-7a4d-4e59-9c0a-1d6e5b8f2a47";
    private static final String BRANCH_ID = "9a1c4e72-5b3d-4f08-8e61-2c7d0a9b3f15";
    private static final String PRODUCT_ID = "5d7e2a91-3c4b-4a6f-9b18-0e2f7c6d4a53";
    public static final String FRANCHISE_ID = "franchiseId";
    public static final String PIZZA_CO = "Pizza Co";
    public static final String BRANCH_ID1 = "branchId";
    public static final String ERROR_RESPONSE = "ErrorResponse";

    @Bean
    public OpenApiCustomizer renameDocs() {
        return openApi -> {
            registerSchemas(openApi);
            mergePath(
                    openApi,
                    "/api/v1/franchises/{franchiseId}",
                    item -> item.patch(operation( new RenameOperationSpec(
                            "renameFranchise",
                            "Rename a franchise",
                            "Franchises",
                            List.of(pathId(FRANCHISE_ID, "Identifier of the franchise.", FRANCHISE_UID)),
                            "FranchiseResponse",
                            map("id", FRANCHISE_UID, "name", PIZZA_CO),
                            "FRANCHISE_NOT_FOUND",
                            "Franchise '" + FRANCHISE_UID + "' does not exist",
                            "A franchise named 'Pizza Co' already exists",
                            "Franchise name must be between 1 and 120 characters"))
                    ));
            mergePath(
                    openApi,
                    "/api/v1/franchises/{franchiseId}/branches/{branchId}",
                    item -> item.patch(operation(
                            new RenameOperationSpec(
                                    "renameBranch",
                            "Rename a branch of a franchise",
                            "Branches",
                            List.of(
                                    pathId(FRANCHISE_ID, "Identifier of the franchise.", FRANCHISE_UID),
                                    pathId(BRANCH_ID1, "Identifier of the branch.", BRANCH_ID)),
                            "BranchResponse",
                            map("id", BRANCH_ID, FRANCHISE_ID, FRANCHISE_UID, "name", "Sur"),
                            "BRANCH_NOT_FOUND",
                            "Branch '" + BRANCH_ID + "' does not exist",
                            "A branch named 'Sur' already exists in this franchise",
                            "Branch name must be between 1 and 120 characters"))
                    ));
            mergePath(
                    openApi,
                    "/api/v1/branches/{branchId}/products/{productId}",
                    item -> item.patch(operation(
                            new RenameOperationSpec(
                                    "renameProduct",
                            "Rename a product of a branch",
                            "Products",
                            List.of(
                                    pathId(BRANCH_ID1, "Identifier of the branch.", BRANCH_ID),
                                    pathId("productId", "Identifier of the product.", PRODUCT_ID)),
                            "ProductResponse",
                            map("id", PRODUCT_ID, BRANCH_ID1, BRANCH_ID, "name", "Pizza", "stock", 10),
                            "PRODUCT_NOT_FOUND",
                            "Product '" + PRODUCT_ID + "' was not found in branch '" + BRANCH_ID + "'",
                            "A product named 'Pizza' already exists in this branch",
                            "Product name must be between 1 and 120 characters"))
                    ));
        };
    }

    private void registerSchemas(OpenAPI openApi) {
        Components components = componentsWithErrorSchema(openApi);
        components.addSchemas("RenameRequest", renameRequestSchema());
    }

    private Schema<?> renameRequestSchema() {
        return new ObjectSchema()
                .description("The new name.")
                .addProperty(
                        "name",
                        new StringSchema()
                                .minLength(1)
                                .maxLength(120)
                                .description("New name. Surrounding spaces are removed; it must stay unique inside its "
                                        + "parent (franchises: globally), ignoring upper and lower case.")
                                .example(PIZZA_CO))
                .required(List.of("name"));
    }

    private PathParameter pathId(String name, String description, String example) {
        PathParameter parameter = new PathParameter();
        parameter.name(name).description(description).required(true).schema(new UUIDSchema()).example(example);
        return parameter;
    }

    private Operation operation(RenameOperationSpec spec) {
        Operation operation = new Operation()
                .operationId(spec.operationId())
                .summary(spec.summary())
                .description("Replaces the name and returns the updated resource. The rename is scoped to its parent: a "
                        + "resource of another parent is never touched.")
                .addTagsItem(spec.tag())
                .requestBody(new RequestBody()
                        .required(true)
                        .content(jsonContent("RenameRequest", "newName", "A valid new name", map("name", PIZZA_CO))))
                .responses(new ApiResponses()
                        .addApiResponse("200", response("Renamed", spec.responseSchema(), "renamed", "The renamed resource", spec.renamed()))
                        .addApiResponse("400", response(
                                "Invalid data: missing, blank or too long name, a name that is not text, malformed body "
                                        + "or an id that is not a UUID",
                                ERROR_RESPONSE,
                                "invalidName",
                                "Blank name",
                                error("INVALID_DATA", spec.invalidMessage())))
                        .addApiResponse("404", response(
                                "The resource does not exist under that parent",
                                ERROR_RESPONSE,
                                "notFound",
                                "Unknown resource",
                                error(spec.notFoundCode(), spec.notFoundMessage())))
                        .addApiResponse("409", response(
                                "Another resource of the same parent already has that name (ignoring case)",
                                ERROR_RESPONSE,
                                "duplicateName",
                                "Name already used",
                                error("DUPLICATE_NAME", spec.duplicateMessage())))
                        .addApiResponse("415", response(
                                "The request is not application/json",
                                ERROR_RESPONSE,
                                "unsupportedMediaType",
                                "Wrong content type",
                                error("UNSUPPORTED_MEDIA_TYPE", "Content type must be application/json")))
                        .addApiResponse("500", response(
                                "Unexpected error; the details are only written to the server log",
                                ERROR_RESPONSE,
                                "unexpectedError",
                                "Unexpected failure",
                                error("INTERNAL_ERROR", "Unexpected error"))));
        spec.parameters().forEach(operation::addParametersItem);
        return operation;
    }

    private Map<String, Object> map(Object... keysAndValues) {
        Map<String, Object> value = new LinkedHashMap<>();
        for (int index = 0; index < keysAndValues.length; index += 2) {
            value.put((String) keysAndValues[index], keysAndValues[index + 1]);
        }
        return value;
    }
}
