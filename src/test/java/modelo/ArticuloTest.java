package modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Date;
import org.junit.jupiter.api.Test;

class ArticuloTest {

    @Test
    void insertarRejectsEmptyNameBeforeConnectingToDatabase() {
        Articulo articulo = articuloValido();
        articulo.setNombre("");

        Exception exception = assertThrows(Exception.class, articulo::insertar);

        assertEquals(
                "Articulo.insertar: error de programación, faltan datos",
                exception.getMessage());
    }

    @Test
    void modificarRejectsNegativeStockBeforeConnectingToDatabase() {
        Articulo articulo = articuloValido();
        articulo.setExistencia(-1);

        Exception exception = assertThrows(Exception.class, articulo::modificar);

        assertEquals(
                "Articulo.insertar: error de programación, faltan datos",
                exception.getMessage());
    }

    private Articulo articuloValido() {
        Articulo articulo = new Articulo();
        articulo.setClave("SW00001");
        articulo.setNombre("Artículo");
        articulo.setMarca("Marca");
        articulo.setFechaSalida(new Date());
        articulo.setTipo("Utilidad");
        articulo.setPrecio(10.0f);
        articulo.setExistencia(0);
        articulo.setRequisitosHW("N/D");
        articulo.setRequisitosSW("N/D");
        articulo.setDescripcion("Artículo de prueba");
        articulo.setImagen("SW00001");
        return articulo;
    }
}
