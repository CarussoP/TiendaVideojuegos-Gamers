package mx.com.cursodia.javaEE2022.acciones.plataformas;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;

@Component
public class FormularioEditarPlataformaAccion extends AccionPlataformas
{
	private final PlataformaServicio plataformaServicio;

	public FormularioEditarPlataformaAccion(PlataformaServicio plataformaServicio)
	{
		this.plataformaServicio = plataformaServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("PLA"));
			request.setAttribute("plataforma", plataformaServicio.buscarPorId(id));
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/plataformas/FormularioPlataforma.jsp";
	}
}
