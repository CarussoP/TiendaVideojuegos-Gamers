package mx.com.cursodia.javaEE2022.acciones;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Contrato de todas las acciones del sistema (Command). La resolucion sigue
 * siendo por nombre de clase para conservar el OCP: una accion nueva es una
 * clase "{Tipo}Accion" en el paquete del dominio, anotada con @Component.
 *
 * La instancia ya no se crea con reflection. Spring la construye e inyecta
 * sus servicios; aqui solo se pide al contenedor. Cada dominio expone una
 * fachada de una linea (AccionVideojuegos, AccionProveedores, etc.).
 */
public abstract class Accion
{
	public abstract String ejecutar(HttpServletRequest request, HttpServletResponse response);

	/**
	 * Resuelve la Accion concreta para una URL tipo "/Tipo.ext" dentro del
	 * paquete indicado, pidiendola al contexto de Spring.
	 *
	 * @param urlServlet   el path del servlet, p.ej. "/MostrarVideojuegos.do"
	 * @param extension    la extension a recortar, p.ej. "do", "pro", "pla", "asig"
	 * @param paqueteAcciones el paquete donde viven las clases "{Tipo}Accion" de ese dominio
	 * @param contexto     el ApplicationContext de la aplicacion web
	 */
	protected static Accion resolver(String urlServlet, String extension, String paqueteAcciones, ApplicationContext contexto) throws AccionException
	{
		String tipo = urlServlet.substring(1, urlServlet.length() - (extension.length() + 1));
		String fqcn = paqueteAcciones + "." + tipo + "Accion";
		try
		{
			Class<?> clase = Class.forName(fqcn);
			return (Accion) contexto.getBean(clase);
		}
		catch(ClassNotFoundException | BeansException | ClassCastException e)
		{
			throw new AccionException("No existe una accion registrada para: " + fqcn, e);
		}
	}
}
