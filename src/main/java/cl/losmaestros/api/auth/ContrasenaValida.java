package cl.losmaestros.api.auth;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.*;
import java.nio.charset.StandardCharsets;

// Comparte el limite real de BCrypt en bytes UTF-8 entre registro y administracion.
@Documented
@Constraint(validatedBy = ContrasenaValida.Validador.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ContrasenaValida {
    String message() default "La contrasena debe contener entre 8 y 72 bytes UTF-8.";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};

    // Null permite omitir la contrasena al editar; @NotBlank la exige al crear.
    class Validador implements ConstraintValidator<ContrasenaValida, String> {
        @Override public boolean isValid(String valor, ConstraintValidatorContext contexto) {
            if (valor == null) return true;
            int bytes = valor.getBytes(StandardCharsets.UTF_8).length;
            return !valor.isBlank() && bytes >= 8 && bytes <= 72;
        }
    }
}
