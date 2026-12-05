package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

@Component
public class BorrarVideojuegoAccion extends AccionVideojuegos
{
	private final VideojuegoServicio videojuegoServicio;

	public BorrarVideojuegoAccion(VideojuegoServicio videojuegoServicio)
	{
		this.videojuegoServicio = videojuegoServicio;
	}

	@Override
	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
	{
		try
		{
			int id = Integer.parseInt(request.getParameter("VJ"));
			videojuegoServicio.borrar(id);
		}
		catch(DataBaseException | NumberFormatException e)
		{
			e.printStackTrace();
		}
		return "/MostrarVideojuegos.do";
	}
}
