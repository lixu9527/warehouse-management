package com.example.warehouse.dto;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockOrderCommentRequestTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void acceptsContentAtLengthLimit() {
        assertTrue(VALIDATOR_FACTORY.getValidator()
                .validate(new StockOrderCommentRequest("字".repeat(500))).isEmpty());
    }

    @Test
    void rejectsBlankContent() {
        assertValidationMessage("  ", "评论内容不能为空");
    }

    @Test
    void rejectsContentOverLengthLimit() {
        assertValidationMessage("字".repeat(501), "评论内容不能超过500个字符");
    }

    private void assertValidationMessage(String content, String message) {
        var violations = VALIDATOR_FACTORY.getValidator().validate(new StockOrderCommentRequest(content));
        assertEquals(1, violations.size());
        assertEquals(message, violations.iterator().next().getMessage());
    }
}
