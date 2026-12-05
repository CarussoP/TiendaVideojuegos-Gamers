package mx.com.cursodia.javaEE2022.acciones.asignaciones;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;

@Component
public class BorrarAsignacionAccion extends AccionAsignaciones
{
	private final AsignacionServicio asignacionServicio;

	public BorrarAsignacionAccion(AsignacionServicio asignacionServicio)
	{
		this.asignacionServicio = asignacionServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("PP"));
			asignacionServicio.borrar(id);
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarAsignaciones.asig";
	}
}
