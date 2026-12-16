package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;

class ValidarUsuarioPsswdTest {

    private final ValidarUsuarioPsswd validator = new ValidarUsuarioPsswd();

    @Test
    void acceptsMinimumAndMaximumLengthPasswords() {
        assertDoesNotThrow(() -> validator.validate(null, null, "abc123"));
        assertDoesNotThrow(() -> validator.validate(null, null, "abcd12345678"));
    }

    @Test
    void rejectsPasswordsOutsideLengthOrCharacterRules() {
        assertInvalidPassword("abc12");
        assertInvalidPassword("abc1234567890");
        assertInvalidPassword("abc12!");
    }

    private void assertInvalidPassword(String value) {
        ValidatorException exception = assertThrows(
                ValidatorException.class,
                () -> validator.validate(null, null, value));
        assertEquals("contraseña incorrecta", exception.getFacesMessage().getSummary());
    }
}
