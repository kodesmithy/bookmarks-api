package io.github.kodesmithy.bookmarks.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The value must be an absolute http or https address with a host. */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = HttpUrlValidator.class)
public @interface HttpUrl {

  String message() default "must be a valid http or https URL";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
