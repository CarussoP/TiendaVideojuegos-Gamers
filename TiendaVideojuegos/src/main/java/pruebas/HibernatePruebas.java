package pruebas;

import java.util.List;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.cliente.OfertaJson;
import mx.com.cursodia.javaEE2022.cliente.OfertasRestCliente;
import mx.com.cursodia.javaEE2022.config.AppConfig;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

/**
 * Clase de pruebas manuales (no JUnit) contra el esquema de 5 tablas.
 * Arranca el mismo contexto de Spring que la aplicacion web, para validar
 * el mapeo y la regla de decision desde consola, sin pasar por servlets/JSP.
 *
 * La impresion va dentro de una transaccion porque toString() navega
 * asociaciones lazy (titulo, proveedor, plataforma) y la sesion tiene que
 * seguir abierta. En la web eso lo hace OpenSessionInViewFilter.
 */
public class HibernatePruebas
{
	private VideojuegoServicio videojuegoServicio;
	private TransactionTemplate transaccion;
	private OfertasRestCliente ofertasRestCliente;

	public static void main(String[] args)
	{
		try(AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(AppConfig.class))
		{
			HibernatePruebas hp = new HibernatePruebas();
			hp.videojuegoServicio = contexto.getBean(VideojuegoServicio.class);
			hp.transaccion = new TransactionTemplate(contexto.getBean(PlatformTransactionManager.class));
			hp.ofertasRestCliente = contexto.getBean(OfertasRestCliente.class);
			hp.mostrarOfertas();
			hp.probarReglaDeDecision();
			if(args.length > 0)
			{
				hp.probarRestTemplate(args[0]);
			}
		}
	}

	private void mostrarOfertas()
	{
		transaccion.executeWithoutResult(status ->
		{
			try
			{
				List<Videojuego> lista = videojuegoServicio.buscarTodos();
				for(Videojuego v : lista)
				{
					System.out.println(v);
				}
			}
			catch(Exception e)
			{
				System.out.println(e.getMessage());
			}
		});
	}

	/** Ejemplo: que proveedores pueden surtir 10 unidades del titulo con cat_vid_id = 1 */
	private void probarReglaDeDecision()
	{
		transaccion.executeWithoutResult(status ->
		{
			try
			{
				List<Videojuego> proveedores = videojuegoServicio.buscarProveedoresQuePuedenSurtir(1, 10);
				for(Videojuego v : proveedores)
				{
					System.out.println(v);
				}
			}
			catch(Exception e)
			{
				System.out.println(e.getMessage());
			}
		});
	}

	/** Si Tomcat ya sirve la app, args[0] es la URL base, p.ej. http://localhost:8080/TiendaVideojuegos */
	private void probarRestTemplate(String baseUrl)
	{
		try
		{
			OfertaJson[] ofertas = ofertasRestCliente.listar(baseUrl);
			if(ofertas == null)
			{
				return;
			}
			for(OfertaJson oferta : ofertas)
			{
				System.out.println(oferta.getVj_id() + " " + oferta.getTitulo());
			}
		}
		catch(Exception e)
		{
			System.out.println(e.getMessage());
		}
	}
}
