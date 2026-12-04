package ce.ventas.usuarios.domain;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioDomainValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<String> camposInvalidos(UsuarioDomain usuario) {
        return validator.validate(usuario).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void usuarioValidoNoTieneErrores() {
        UsuarioDomain usuario = UsuarioDomain.builder()
                .nombre("Ana").correoElectronico("ana@correo.com").password("clave1234").build();
        assertTrue(camposInvalidos(usuario).isEmpty());
    }

    @Test
    void nombreVacioOEnBlancoEsInvalido() {
        UsuarioDomain vacio = UsuarioDomain.builder()
                .nombre("").correoElectronico("ana@correo.com").password("clave1234").build();
        UsuarioDomain blanco = UsuarioDomain.builder()
                .nombre("   ").correoElectronico("ana@correo.com").password("clave1234").build();
        assertEquals(Set.of("nombre"), camposInvalidos(vacio));
        assertEquals(Set.of("nombre"), camposInvalidos(blanco));
    }

    @Test
    void passwordVaciaONulaEsInvalida() {
        UsuarioDomain vacia = UsuarioDomain.builder()
                .nombre("Ana").correoElectronico("ana@correo.com").password("").build();
        UsuarioDomain nula = UsuarioDomain.builder()
                .nombre("Ana").correoElectronico("ana@correo.com").build();
        assertEquals(Set.of("password"), camposInvalidos(vacia));
        assertEquals(Set.of("password"), camposInvalidos(nula));
    }

    @Test
    void correoConFormatoInvalidoOVacioEsInvalido() {
        UsuarioDomain malFormato = UsuarioDomain.builder()
                .nombre("Ana").correoElectronico("no-es-correo").password("clave1234").build();
        UsuarioDomain vacio = UsuarioDomain.builder()
                .nombre("Ana").correoElectronico("").password("clave1234").build();
        assertEquals(Set.of("correoElectronico"), camposInvalidos(malFormato));
        assertTrue(camposInvalidos(vacio).contains("correoElectronico"));
    }
}
