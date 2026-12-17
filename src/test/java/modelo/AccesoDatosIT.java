package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

class AccesoDatosIT {

    @Test
    void readsSeededCatalogFromIsolatedLocalDatabase() throws Exception {
        Assumptions.assumeTrue(
                "isolated-local".equals(System.getProperty("tiendasw.it.confirm")),
                "Opt-in required; use only a freshly prepared isolated local test database.");

        Articulo[] articulos = new Articulo().buscarTodos();
        Set<String> claves = Arrays.stream(articulos)
                .map(Articulo::getClave)
                .collect(Collectors.toSet());

        assertEquals(4, articulos.length);
        assertTrue(claves.containsAll(Set.of("SW00001", "SW00002", "SW00003", "SW00004")));
        assertTrue(Arrays.stream(articulos).allMatch(articulo -> articulo.getBajaLogica() == 0));
    }
}
