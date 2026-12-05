package mx.com.cursodia.javaEE2022.acciones.asignaciones;

import org.springframework.context.ApplicationContext;

import mx.com.cursodia.javaEE2022.acciones.Accion;
import mx.com.cursodia.javaEE2022.acciones.AccionException;

/**
 * Punto de entrada del dominio Asignaciones (proveedores_plataformas: que
 * plataformas maneja cada proveedor). La instancia sale del contenedor de Spring.
 */
public abstract class AccionAsignaciones extends Accion
{
	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.asignaciones";
	private static final String EXTENSION = "asig";

	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
	{
		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
	}
}
