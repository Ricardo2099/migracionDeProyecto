package modelo.jbs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import modelo.Articulo;
import org.junit.jupiter.api.Test;

class ConsultaArticulosTest {

    @Test
    void filtersAcrossArticleFieldsWithoutCaseSensitivity() throws Exception {
        ConsultaArticulos consulta = new ConsultaArticulos();
        Articulo articulo = articulo("SW00001", "Microsoft Office", "Microsoft", "Ofimática");

        assertTrue(coincide(consulta, articulo, "OFFICE"));
        assertTrue(coincide(consulta, articulo, "microsoft"));
        assertTrue(coincide(consulta, articulo, "ofimática"));
        assertFalse(coincide(consulta, articulo, "autocad"));
    }

    @Test
    void paginatesResultsAndStopsAtBothBounds() throws Exception {
        ConsultaArticulos consulta = new ConsultaArticulos();
        setCachedResults(consulta, List.of(
                articulo("A000001", "A", "M", "T"),
                articulo("A000002", "B", "M", "T"),
                articulo("A000003", "C", "M", "T"),
                articulo("A000004", "D", "M", "T")));

        assertEquals(3, consulta.getLista().length);
        assertEquals(2, consulta.getTotalPaginas());
        assertFalse(consulta.isHayPaginaAnterior());
        assertTrue(consulta.isHayPaginaSiguiente());

        consulta.paginaSiguiente();
        assertEquals(1, consulta.getLista().length);
        assertTrue(consulta.isHayPaginaAnterior());
        assertFalse(consulta.isHayPaginaSiguiente());

        consulta.paginaSiguiente();
        assertEquals(2, consulta.getPaginaMostrada());
        consulta.paginaAnterior();
        assertEquals(3, consulta.getLista().length);
    }

    @Test
    void filterChangeResetsPageAndEmptyResultsHaveNoPages() throws Exception {
        ConsultaArticulos consulta = new ConsultaArticulos();
        setCachedResults(consulta, List.of(
                articulo("A000001", "A", "M", "T"),
                articulo("A000002", "B", "M", "T"),
                articulo("A000003", "C", "M", "T"),
                articulo("A000004", "D", "M", "T")));
        consulta.paginaSiguiente();
        assertTrue(consulta.isHayPaginaAnterior());

        consulta.setFiltro("nuevo filtro");
        assertFalse(consulta.isHayPaginaAnterior());

        ConsultaArticulos sinResultados = new ConsultaArticulos();
        setCachedResults(sinResultados, List.of());
        assertEquals(0, sinResultados.getLista().length);
        assertEquals(0, sinResultados.getTotalResultados());
        assertEquals(0, sinResultados.getTotalPaginas());
        assertFalse(sinResultados.isHayPaginaSiguiente());
    }

    private boolean coincide(ConsultaArticulos consulta, Articulo articulo, String termino)
            throws Exception {
        Method method = ConsultaArticulos.class.getDeclaredMethod(
                "coincide", Articulo.class, String.class);
        method.setAccessible(true);
        return (boolean) method.invoke(consulta, articulo, termino);
    }

    private void setCachedResults(ConsultaArticulos consulta, List<Articulo> results)
            throws Exception {
        Field field = ConsultaArticulos.class.getDeclaredField("resultadosFiltrados");
        field.setAccessible(true);
        field.set(consulta, new ArrayList<>(results));
    }

    private Articulo articulo(String clave, String nombre, String marca, String tipo) {
        Articulo articulo = new Articulo();
        articulo.setClave(clave);
        articulo.setNombre(nombre);
        articulo.setMarca(marca);
        articulo.setTipo(tipo);
        articulo.setDescripcion("Descripción de prueba");
        return articulo;
    }
}
