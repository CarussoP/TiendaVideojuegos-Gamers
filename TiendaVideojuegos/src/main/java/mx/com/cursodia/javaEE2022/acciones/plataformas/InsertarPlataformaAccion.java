package mx.com.cursodia.javaEE2022.acciones.plataformas;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;

@Component
public class InsertarPlataformaAccion extends AccionPlataformas
{
	private final PlataformaServicio plataformaServicio;

	public InsertarPlataformaAccion(PlataformaServicio plataformaServicio)
	{
		this.plataformaServicio = plataformaServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			plataformaServicio.insertar(new Plataforma(request.getParameter("NOM"), request.getParameter("COMP")));
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		return "/MostrarPlataformas.pla";
	}
}
