package modelo.validadores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;

class ValidarFechaSalidaTest {

    private final ValidarFechaSalida validator = new ValidarFechaSalida();

    @Test
    void acceptsDateConvertedByFaces() {
        Date leapDay = Date.from(Instant.parse("2024-02-29T12:00:00Z"));

        assertDoesNotThrow(() -> validator.validate(null, null, leapDay));
    }
}
