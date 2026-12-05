package mx.com.cursodia.javaEE2022.acciones.proveedores;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class BorrarProveedorAccion extends AccionProveedores
{
	private final ProveedorServicio proveedorServicio;

	public BorrarProveedorAccion(ProveedorServicio proveedorServicio)
	{
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("PROV"));
			proveedorServicio.borrar(id);
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarProveedores.pro";
	}
}
