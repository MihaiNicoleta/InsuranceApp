package org.example.insuranceapp.error;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomExceptionHandlerTest {

    private CustomExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new CustomExceptionHandler();
    }

    // ===================== BusinessException =====================

    @Test
    void handleBusinessException_shouldReturnStatusFromErrorCode() {
        // Arrange
        BusinessException ex = new BusinessException(
                List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))
        );

        // Act
        ResponseEntity<List<ErrorModel>> response = handler.handleBusinessException(ex);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("CLIENT_NOT_FOUND", response.getBody().get(0).getCode());
    }

    @Test
    void handleBusinessException_shouldFallbackTo400_whenCodeIsUnknown() {
        BusinessException ex = new BusinessException(
                List.of(new ErrorModel("SOMETHING_UNKNOWN", "whatever"))
        );

        // Act
        ResponseEntity<List<ErrorModel>> response = handler.handleBusinessException(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("SOMETHING_UNKNOWN", response.getBody().get(0).getCode());
    }

    // ===================== ValidationException =====================

    @Test
    void handleValidationException_shouldReturn400_withFieldErrors() {
        // Arrange
        Object target = new Object();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(target, "target");

        bindingResult.addError(new FieldError("target", "name", "must not be blank"));
        bindingResult.addError(new FieldError("target", "email", "must be a well-formed email"));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        // Act
        ResponseEntity<List<ErrorModel>> response = handler.handleValidationException(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());

        // first error
        assertEquals("name", response.getBody().get(0).getCode());
        assertEquals("must not be blank", response.getBody().get(0).getMessage());

        // second error
        assertEquals("email", response.getBody().get(1).getCode());
        assertEquals("must be a well-formed email", response.getBody().get(1).getMessage());
    }

    // ===================== Json parse errors =====================

    @Test
    void handleJsonParseError_shouldReturn400InvalidRequestBody_whenMalformedJson() {
        // Arrange (no InvalidFormatException cause)
        MockHttpInputMessage inputMessage =
                new MockHttpInputMessage("{}".getBytes(StandardCharsets.UTF_8));

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("Malformed JSON", inputMessage);

        // Act
        ResponseEntity<List<ErrorModel>> response = handler.handleJsonParseError(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("InvalidRequestBody", response.getBody().get(0).getCode());
        assertEquals("Malformed JSON", response.getBody().get(0).getMessage());
    }

    enum DummyEnum {A, B}

    @Test
    void handleJsonParseError_shouldReturn400InvalidEnumValue_whenEnumIsInvalid() {

        InvalidFormatException ife = new InvalidFormatException(
                null,
                "Invalid enum value",
                "ABCDE",
                DummyEnum.class
        );

        MockHttpInputMessage inputMessage =
                new MockHttpInputMessage("{\"buildingType\":\"ABCDE\"}".getBytes(StandardCharsets.UTF_8));

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("JSON parse error", ife, inputMessage);

        // Act
        ResponseEntity<List<ErrorModel>> response = handler.handleJsonParseError(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        assertEquals("InvalidEnumValue", response.getBody().get(0).getCode());
        assertTrue(response.getBody().get(0).getMessage().startsWith("Value must be one of:"));
        assertTrue(response.getBody().get(0).getMessage().contains("A"));
        assertTrue(response.getBody().get(0).getMessage().contains("B"));
    }

    @Test
    void handleJsonParseError_shouldFallbackToMalformedJson_whenTargetTypeIsNull() {
        InvalidFormatException ife = mock(InvalidFormatException.class);
        when(ife.getTargetType()).thenReturn(null);

        MockHttpInputMessage inputMessage =
                new MockHttpInputMessage("{\"field\":\"ABCDE\"}".getBytes(StandardCharsets.UTF_8));

        HttpMessageNotReadableException ex =
                new HttpMessageNotReadableException("JSON parse error", ife, inputMessage);

        ResponseEntity<List<ErrorModel>> response = handler.handleJsonParseError(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("InvalidRequestBody", response.getBody().get(0).getCode());
        assertEquals("Malformed JSON", response.getBody().get(0).getMessage());
    }

}
