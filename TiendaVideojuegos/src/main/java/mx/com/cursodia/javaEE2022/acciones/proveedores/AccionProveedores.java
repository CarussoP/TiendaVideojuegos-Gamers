package mx.com.cursodia.javaEE2022.acciones.proveedores;

import org.springframework.context.ApplicationContext;

import mx.com.cursodia.javaEE2022.acciones.Accion;
import mx.com.cursodia.javaEE2022.acciones.AccionException;

/**
 * Punto de entrada del dominio Proveedores (cat_proveedores). La instancia
 * sale del contenedor de Spring.
 */
public abstract class AccionProveedores extends Accion
{
	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.proveedores";
	private static final String EXTENSION = "pro";

	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
	{
		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
	}
}
