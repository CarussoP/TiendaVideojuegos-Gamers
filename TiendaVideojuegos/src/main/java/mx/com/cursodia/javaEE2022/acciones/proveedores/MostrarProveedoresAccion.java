package mx.com.cursodia.javaEE2022.acciones.proveedores;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class MostrarProveedoresAccion extends AccionProveedores
{
	private final ProveedorServicio proveedorServicio;

	public MostrarProveedoresAccion(ProveedorServicio proveedorServicio)
	{
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		List<Proveedor> listaDeProveedores = null;
		try
		{
			listaDeProveedores = proveedorServicio.buscarTodos();
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDeProveedores", listaDeProveedores);
		return "/proveedores/MostrarProveedores.jsp";
	}
}
