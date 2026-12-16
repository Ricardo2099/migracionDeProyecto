package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

class ValidarUsuarioNombreTest {

    private final ValidarUsuarioNombre validator = new ValidarUsuarioNombre();

    @Test
    void acceptsMinimumAndMaximumLengthNames() {
        assertDoesNotThrow(() -> validator.validate(null, null, "abc"));
        assertDoesNotThrow(() -> validator.validate(null, null, "abcdefghijklmnopqrst"));
    }

    @Test
    void rejectsNamesOutsideLengthOrCharacterRules() {
        assertInvalidName("ab");
        assertInvalidName("abcdefghijklmnopqrstu");
        assertInvalidName("user_name");
    }

    private void assertInvalidName(String value) {
        ValidatorException exception = assertThrows(
                ValidatorException.class,
                () -> validator.validate(null, null, value));
        assertEquals("nombre incorrecto", exception.getFacesMessage().getSummary());
    }
}
