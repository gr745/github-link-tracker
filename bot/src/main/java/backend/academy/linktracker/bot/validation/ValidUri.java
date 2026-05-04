package backend.academy.linktracker.bot.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = UriValidator.class)
public @interface ValidUri {
    String message() default "Некорректный формат URI";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
