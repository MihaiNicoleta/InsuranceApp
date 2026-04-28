package org.example.insuranceapp.error;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class BusinessException extends RuntimeException {
    private final transient List<ErrorModel> errors;
}