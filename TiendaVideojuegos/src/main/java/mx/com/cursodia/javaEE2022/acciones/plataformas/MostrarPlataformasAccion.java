package mx.com.cursodia.javaEE2022.acciones.plataformas;

import java.util.List;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;

@Component
public class MostrarPlataformasAccion extends AccionPlataformas
{
	private final PlataformaServicio plataformaServicio;

	public MostrarPlataformasAccion(PlataformaServicio plataformaServicio)
	{
		this.plataformaServicio = plataformaServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		List<Plataforma> listaDePlataformas = null;
		try
		{
			listaDePlataformas = plataformaServicio.buscarTodas();
		}
		catch(DataBaseException e)
		{
			e.printStackTrace();
		}
		request.setAttribute("listaDePlataformas", listaDePlataformas);
		return "/plataformas/MostrarPlataformas.jsp";
	}
}
