package com.example.chargePix.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.hibernate.validator.internal.constraintvalidators.hv.br.CPFValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.br.CNPJValidator;

public class DocumentValidatorImplementation implements ConstraintValidator<DocumentValidator, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return false;

        value = value.replaceAll("\\D", ""); // remove any non-numerical caracter

        try {
            if (value.length() == 11) { // CPF
                CPFValidator cpfValidator = new CPFValidator();
                cpfValidator.initialize(null);
                return cpfValidator.isValid(value, null);
            } else if (value.length() == 14) { // CNPJ
                CNPJValidator cnpjValidator = new CNPJValidator();
                cnpjValidator.initialize(null);
                return cnpjValidator.isValid(value, null);
            } else {
                return false;
            }
        } catch (Exception e) {
            return false;
        }
    }
}
