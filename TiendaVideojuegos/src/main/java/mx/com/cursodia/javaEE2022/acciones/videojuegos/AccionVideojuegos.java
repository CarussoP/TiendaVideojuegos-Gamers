package mx.com.cursodia.javaEE2022.acciones.videojuegos;

import org.springframework.context.ApplicationContext;

import mx.com.cursodia.javaEE2022.acciones.Accion;
import mx.com.cursodia.javaEE2022.acciones.AccionException;

/**
 * Punto de entrada del dominio Videojuegos (la oferta proveedor-titulo).
 * Fija su propio paquete y extension de URL; el ControladorVideojuegos solo
 * conoce este metodo, nunca las clases concretas. La instancia sale del
 * contenedor de Spring.
 */
public abstract class AccionVideojuegos extends Accion
{
	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.videojuegos";
	private static final String EXTENSION = "do";

	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
	{
		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
	}
}
