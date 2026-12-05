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

/**
 * Reemplaza el "if" hardcodeado que antes vivia en el Controlador
 * (comparaba el parametro Proveedor contra "Seleccionar" ahi mismo). Esa
 * decision es logica de negocio de ESTE dominio, asi que ahora vive aqui:
 * el controlador vuelve a ser agnostico, solo enruta.
 */
@Component
public class FiltrarVideojuegosPorProveedorAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;
	private final ProveedorServicio proveedorServicio;

	public FiltrarVideojuegosPorProveedorAccion(VideojuegoServicio videojuegoServicio, ProveedorServicio proveedorServicio)
	{
		this.videojuegoServicio = videojuegoServicio;
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		String proveedorParam = request.getParameter("Proveedor");
		List<Videojuego> listaDeOfertas = null;
		List<Proveedor> listaDeProveedores = null;
		try
		{
			if(proveedorParam == null || proveedorParam.equals("Seleccionar"))
			{
				listaDeOfertas = videojuegoServicio.buscarTodos();
			}
			else
			{
				listaDeOfertas = videojuegoServicio.filtrarPorProveedor(Integer.parseInt(proveedorParam));
			}
			listaDeProveedores = proveedorServicio.buscarTodos();
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDeOfertas", listaDeOfertas);
		request.setAttribute("listaDeProveedores", listaDeProveedores);
		return "/videojuegos/MostrarVideojuegos.jsp";
	}
}
