package modelo.jbs;
import modelo.Articulo;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import jakarta.inject.Named;
import jakarta.faces.view.ViewScoped;

@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable{

    private static final long serialVersionUID = 1L;
    private static final int ARTICULOS_POR_PAGINA = 3;

    private String filtro;
    private int paginaActual;
    private List<Articulo> resultadosFiltrados;
    private boolean errorConsulta;

    public String getFiltro() {
        return filtro;
    }

    public void setFiltro(String filtro) {
        if (!Objects.equals(this.filtro, filtro)) {
            this.filtro = filtro;
            paginaActual = 0;
            resultadosFiltrados = null;
            errorConsulta = false;
        }
    }

    public String buscar() {
        paginaActual = 0;
        return null;
    }

    public String limpiar() {
        filtro = "";
        paginaActual = 0;
        resultadosFiltrados = null;
        errorConsulta = false;
        return null;
    }

    public Articulo[] getLista() {
        List<Articulo> resultados = getResultadosFiltrados();
        int inicio = paginaActual * ARTICULOS_POR_PAGINA;
        if (inicio >= resultados.size() && !resultados.isEmpty()) {
            paginaActual = getTotalPaginas() - 1;
            inicio = paginaActual * ARTICULOS_POR_PAGINA;
        }
        int fin = Math.min(inicio + ARTICULOS_POR_PAGINA, resultados.size());
        return resultados.subList(inicio, fin).toArray(new Articulo[0]);
    }

    public int getTotalResultados() {
        return getResultadosFiltrados().size();
    }

    public int getTotalPaginas() {
        int total = getTotalResultados();
        return (total + ARTICULOS_POR_PAGINA - 1) / ARTICULOS_POR_PAGINA;
    }

    public int getPaginaMostrada() {
        return getTotalPaginas() == 0 ? 0 : paginaActual + 1;
    }

    public boolean isHayPaginaAnterior() {
        return paginaActual > 0;
    }

    public boolean isHayPaginaSiguiente() {
        return paginaActual + 1 < getTotalPaginas();
    }

    public String paginaAnterior() {
        if (isHayPaginaAnterior()) {
            paginaActual--;
        }
        return null;
    }

    public String paginaSiguiente() {
        if (isHayPaginaSiguiente()) {
            paginaActual++;
        }
        return null;
    }

    public boolean isErrorConsulta() {
        getResultadosFiltrados();
        return errorConsulta;
    }

    private List<Articulo> getResultadosFiltrados() {
        if (resultadosFiltrados == null) {
            Articulo[] articulos;
            try {
                articulos = new Articulo().buscarTodos();
            } catch (Exception e) {
                errorConsulta = true;
                e.printStackTrace();
                resultadosFiltrados = new ArrayList<>();
                return resultadosFiltrados;
            }

            resultadosFiltrados = new ArrayList<>();
            if (articulos != null) {
                String termino = filtro == null ? "" : filtro.trim();
                for (Articulo articulo : articulos) {
                    if (termino.isEmpty() || coincide(articulo, termino)) {
                        resultadosFiltrados.add(articulo);
                    }
                }
            }
        }
        return resultadosFiltrados;
    }

    private boolean coincide(Articulo articulo, String termino) {
        String terminoNormalizado = termino.toLowerCase(Locale.ROOT);
        return contiene(articulo.getClave(), terminoNormalizado)
                || contiene(articulo.getNombre(), terminoNormalizado)
                || contiene(articulo.getMarca(), terminoNormalizado)
                || contiene(articulo.getTipo(), terminoNormalizado)
                || contiene(articulo.getDescripcion(), terminoNormalizado);
    }

    private boolean contiene(String valor, String termino) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(termino);
    }
}
