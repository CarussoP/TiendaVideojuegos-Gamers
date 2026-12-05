package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;

@Component
public class FormularioInsertarVideojuegoAccion extends AccionVideojuegos
{
	private final VideojuegoCatalogoServicio catalogoServicio;
	private final ProveedorServicio proveedorServicio;

	public FormularioInsertarVideojuegoAccion(VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
	{
		this.catalogoServicio = catalogoServicio;
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		List<VideojuegoCatalogo> listaDeCatalogo = null;
		List<Proveedor> listaDeProveedores = null;
		try
		{
			listaDeCatalogo = catalogoServicio.buscarTodos();
			listaDeProveedores = proveedorServicio.buscarTodos();
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDeCatalogo", listaDeCatalogo);
		request.setAttribute("listaDeProveedores", listaDeProveedores);
		return "/videojuegos/FormularioVideojuego.jsp";
	}
}
