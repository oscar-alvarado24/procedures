package com.colombia.eps.api.helper;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.stream.Collectors;

public class EnumValueValidator implements ConstraintValidator<ValidEnumValue, String> {

    private Enum<?>[] enumConstants;

    @Override
    public void initialize(ValidEnumValue annotation) {
        this.enumConstants = annotation.enumClass().getEnumConstants();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }

        boolean isValid = Arrays.stream(enumConstants)
                .anyMatch(enumConstant -> enumConstant.name().equalsIgnoreCase(value));

        if (!isValid) {
            context.disableDefaultConstraintViolation();
            String validValues = Arrays.stream(enumConstants)
                    .map(Enum::name)
                    .collect(Collectors.joining(", "));
            context.buildConstraintViolationWithTemplate(
                    "invalid value: '" + value + "'. Allowed values: " + validValues
            ).addConstraintViolation();
        }

        return isValid;
    }
}