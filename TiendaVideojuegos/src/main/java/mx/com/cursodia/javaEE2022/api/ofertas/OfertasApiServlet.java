package mx.com.cursodia.javaEE2022.api.ofertas;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.api.JsonUtil;
import mx.com.cursodia.javaEE2022.cliente.OfertaJson;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

/**
 * GET /api/ofertas — listado JSON que consume RestTemplate.
 * El servlet lo crea Tomcat; el servicio sale del contexto de Spring.
 */
public class OfertasApiServlet extends HttpServlet
{
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
		VideojuegoServicio servicio = contexto.getBean(VideojuegoServicio.class);
		try
		{
			List<OfertaJson> cuerpo = new ArrayList<>();
			for(Videojuego oferta : servicio.buscarTodos())
			{
				cuerpo.add(aJson(oferta));
			}
			JsonUtil.write(response, HttpServletResponse.SC_OK, cuerpo);
		}
		catch(DataBaseException e)
		{
			JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	private static OfertaJson aJson(Videojuego oferta)
	{
		OfertaJson json = new OfertaJson();
		json.setVj_id(oferta.getVj_id());
		json.setTitulo(oferta.getVideojuegoCatalogo() != null ? oferta.getVideojuegoCatalogo().getCat_vid_nombre() : null);
		json.setProveedor(oferta.getProveedor() != null ? oferta.getProveedor().getCat_prov_nombre() : null);
		json.setVj_precio_compra(oferta.getVj_precio_compra());
		json.setVj_precio_venta(oferta.getVj_precio_venta());
		json.setVj_cantidad(oferta.getVj_cantidad());
		return json;
	}
}
