package mx.com.cursodia.javaEE2022.acciones.asignaciones;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;

@Component
public class FormularioInsertarAsignacionAccion extends AccionAsignaciones
{
	private final ProveedorServicio proveedorServicio;
	private final PlataformaServicio plataformaServicio;

	public FormularioInsertarAsignacionAccion(ProveedorServicio proveedorServicio, PlataformaServicio plataformaServicio)
	{
		this.proveedorServicio = proveedorServicio;
		this.plataformaServicio = plataformaServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			request.setAttribute("listaDeProveedores", proveedorServicio.buscarTodos());
			request.setAttribute("listaDePlataformas", plataformaServicio.buscarTodas());
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		return "/asignaciones/FormularioAsignacion.jsp";
	}
}
