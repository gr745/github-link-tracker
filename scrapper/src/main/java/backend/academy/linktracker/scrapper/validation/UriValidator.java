package backend.academy.linktracker.scrapper.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.net.URI;

public class UriValidator implements ConstraintValidator<ValidUri, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) return true;
        try {
            new URI(value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
