package com.pragma.franquicias.api.docs;

import io.swagger.v3.oas.models.parameters.PathParameter;

import java.util.List;
import java.util.Map;

public record RenameOperationSpec(
        String operationId,
        String summary,
        String tag,
        List<PathParameter> parameters,
        String responseSchema,
        Map<String, Object> renamed,
        String notFoundCode,
        String notFoundMessage,
        String duplicateMessage,
        String invalidMessage
) { }
