package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

@Component
public class MostrarVideojuegosAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;
	private final ProveedorServicio proveedorServicio;

	public MostrarVideojuegosAccion(VideojuegoServicio videojuegoServicio, ProveedorServicio proveedorServicio)
	{
		this.videojuegoServicio = videojuegoServicio;
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		List<Videojuego> listaDeOfertas = null;
		List<Proveedor> listaDeProveedores = null;
		try
		{
			listaDeOfertas = videojuegoServicio.buscarTodos();
			listaDeProveedores = proveedorServicio.buscarTodos();
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDeOfertas", listaDeOfertas);
		request.setAttribute("listaDeProveedores", listaDeProveedores);
		return "/videojuegos/MostrarVideojuegos.jsp";
	}
}
