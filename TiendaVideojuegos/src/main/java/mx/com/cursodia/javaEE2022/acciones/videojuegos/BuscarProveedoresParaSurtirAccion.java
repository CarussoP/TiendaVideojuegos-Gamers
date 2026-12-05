package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

/**
 * LA REGLA DE DECISION: dado un titulo del catalogo y una cantidad
 * requerida, muestra que proveedores pueden surtirla (tienen stock
 * suficiente Y estan autorizados para esa plataforma).
 */
@Component
public class BuscarProveedoresParaSurtirAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;
	private final VideojuegoCatalogoServicio catalogoServicio;

	public BuscarProveedoresParaSurtirAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio)
	{
		this.videojuegoServicio = videojuegoServicio;
		this.catalogoServicio = catalogoServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			request.setAttribute("listaDeCatalogo", catalogoServicio.buscarTodos());

			String catVidParam = request.getParameter("CATVID");
			String cantParam = request.getParameter("CANT");
			if(catVidParam != null && !catVidParam.isEmpty() && cantParam != null && !cantParam.isEmpty())
			{
				int catVidId = Integer.parseInt(catVidParam);
				int cantidad = Integer.parseInt(cantParam);
				List<Videojuego> proveedoresQuePuedenSurtir = videojuegoServicio.buscarProveedoresQuePuedenSurtir(catVidId, cantidad);
				request.setAttribute("proveedoresQuePuedenSurtir", proveedoresQuePuedenSurtir);
				request.setAttribute("catVidIdConsultado", catVidId);
				request.setAttribute("cantidadConsultada", cantidad);
			}
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/videojuegos/BuscarProveedores.jsp";
	}
}
