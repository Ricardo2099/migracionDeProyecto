package modelo.filtro;
import java.io.IOException;

import jakarta.servlet.*;
import jakarta.servlet.http.*;

import modelo.jbs.Identificado;

public class FiltroAcceso implements Filter {
	FilterConfig config = null;
	ServletContext servletContext = null;

	public void init(FilterConfig filterConfig) throws ServletException{
		config = filterConfig;
		servletContext = config.getServletContext();
	}
	
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
	throws IOException, ServletException{
		HttpServletRequest httpRequest = (HttpServletRequest)request;
		HttpServletResponse httpResponse = (HttpServletResponse)response;
		HttpSession session = httpRequest.getSession(false);
		Identificado identificado = session == null
				? null
				: (Identificado)session.getAttribute("oIdentificado");
		if (identificado == null || !identificado.isAdministrador()) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/faces/index.xhtml");
			return;
		}
		chain.doFilter(request, response);
	}

	public void destroy() {
	}


}
