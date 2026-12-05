package mx.com.cursodia.javaEE2022.acciones.proveedores;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class InsertarProveedorAccion extends AccionProveedores
{
	private final ProveedorServicio proveedorServicio;

	public InsertarProveedorAccion(ProveedorServicio proveedorServicio)
	{
		this.proveedorServicio = proveedorServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			String nombre = request.getParameter("NOM");
			String tel = request.getParameter("TEL");
			String correo = request.getParameter("MAIL");
			String direccion = request.getParameter("DIR");
			proveedorServicio.insertar(new Proveedor(nombre, tel, correo, direccion));
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		return "/MostrarProveedores.pro";
	}
}
