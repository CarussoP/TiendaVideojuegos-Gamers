package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

@Component
public class ModificarVideojuegoAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;
	private final VideojuegoCatalogoServicio catalogoServicio;
	private final ProveedorServicio proveedorServicio;

	public ModificarVideojuegoAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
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
			VideojuegoCatalogo catalogo = catalogoServicio.buscarPorId(Integer.parseInt(request.getParameter("CATVID")));
			Proveedor proveedor = proveedorServicio.buscarPorId(Integer.parseInt(request.getParameter("CATPROV")));
			float precioCompra = Float.parseFloat(request.getParameter("PCOMPRA"));
			float precioVenta = Float.parseFloat(request.getParameter("PVENTA"));
			int cantidad = Integer.parseInt(request.getParameter("CANT"));
			Videojuego oferta = new Videojuego(catalogo, proveedor, precioCompra, precioVenta, cantidad);
			oferta.setVj_id(id);
			videojuegoServicio.actualizar(oferta);
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarVideojuegos.do";
	}
}
