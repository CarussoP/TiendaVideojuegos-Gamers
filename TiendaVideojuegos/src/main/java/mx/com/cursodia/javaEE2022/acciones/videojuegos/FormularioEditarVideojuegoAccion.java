package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

@Component
public class FormularioEditarVideojuegoAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;
	private final VideojuegoCatalogoServicio catalogoServicio;
	private final ProveedorServicio proveedorServicio;

	public FormularioEditarVideojuegoAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
	{
		this.videojuegoServicio = videojuegoServicio;
		this.catalogoServicio = catalogoServicio;
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("VJ"));
			request.setAttribute("oferta", videojuegoServicio.buscarPorId(id));
			request.setAttribute("listaDeCatalogo", catalogoServicio.buscarTodos());
			request.setAttribute("listaDeProveedores", proveedorServicio.buscarTodos());
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/videojuegos/FormularioVideojuego.jsp";
	}
}
