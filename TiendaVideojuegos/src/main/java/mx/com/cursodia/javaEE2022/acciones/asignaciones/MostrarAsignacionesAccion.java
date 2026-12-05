package mx.com.cursodia.javaEE2022.acciones.asignaciones;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;

@Component
public class MostrarAsignacionesAccion extends AccionAsignaciones
{
	private final AsignacionServicio asignacionServicio;

	public MostrarAsignacionesAccion(AsignacionServicio asignacionServicio)
	{
		this.asignacionServicio = asignacionServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		List<ProveedorPlataforma> listaDeAsignaciones = null;
		try
		{
			listaDeAsignaciones = asignacionServicio.buscarTodas();
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDeAsignaciones", listaDeAsignaciones);
		return "/asignaciones/MostrarAsignaciones.jsp";
	}
}
