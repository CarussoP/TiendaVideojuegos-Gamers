package mx.com.cursodia.javaEE2022.acciones.proveedores;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class ModificarProveedorAccion extends AccionProveedores
{
	private final ProveedorServicio proveedorServicio;

	public ModificarProveedorAccion(ProveedorServicio proveedorServicio)
	{
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("PROV"));
			Proveedor proveedor = new Proveedor(request.getParameter("NOM"), request.getParameter("TEL"),
					request.getParameter("MAIL"), request.getParameter("DIR"));
			proveedor.setCat_prov_id(id);
			proveedorServicio.actualizar(proveedor);
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarProveedores.pro";
	}
}
