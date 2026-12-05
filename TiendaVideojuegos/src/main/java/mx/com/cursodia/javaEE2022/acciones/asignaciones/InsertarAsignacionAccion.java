package mx.com.cursodia.javaEE2022.acciones.asignaciones;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;
import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class InsertarAsignacionAccion extends AccionAsignaciones
{
	private final AsignacionServicio asignacionServicio;
	private final ProveedorServicio proveedorServicio;
	private final PlataformaServicio plataformaServicio;

	public InsertarAsignacionAccion(AsignacionServicio asignacionServicio, ProveedorServicio proveedorServicio, PlataformaServicio plataformaServicio)
	{
		this.asignacionServicio = asignacionServicio;
		this.proveedorServicio = proveedorServicio;
		this.plataformaServicio = plataformaServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			Proveedor proveedor = proveedorServicio.buscarPorId(Integer.parseInt(request.getParameter("PROV")));
			Plataforma plataforma = plataformaServicio.buscarPorId(Integer.parseInt(request.getParameter("PLA")));
			asignacionServicio.insertar(new ProveedorPlataforma(proveedor, plataforma));
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarAsignaciones.asig";
	}
}
