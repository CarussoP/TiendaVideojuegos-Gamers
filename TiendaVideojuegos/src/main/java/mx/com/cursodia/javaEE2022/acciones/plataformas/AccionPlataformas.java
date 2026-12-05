package mx.com.cursodia.javaEE2022.acciones.plataformas;

import org.springframework.context.ApplicationContext;

import mx.com.cursodia.javaEE2022.acciones.Accion;
import mx.com.cursodia.javaEE2022.acciones.AccionException;

/**
 * Punto de entrada del dominio Plataformas (cat_plataformas). La instancia
 * sale del contenedor de Spring.
 */
public abstract class AccionPlataformas extends Accion
{
	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.plataformas";
	private static final String EXTENSION = "pla";

	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
	{
		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
	}
}
