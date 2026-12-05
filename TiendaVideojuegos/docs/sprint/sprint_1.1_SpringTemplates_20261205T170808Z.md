# Sprint 1.1 — SpringTemplates

Fecha UTC: 20261205T170808Z

Base de comparacion: estado del working tree al cerrar el sprint 1 (Spring Framework), capturado antes de DaoTemplate. `git HEAD` sigue siendo el respaldo `0.1.0` y mezclaria el sprint 1 con este; el diff de este reporte es contra esa foto previa.

Este MD sustituye al reporte anterior del mismo sprint como registro de la implementacion completa hasta ahora. El archivo previo no se edito.

## 1. Objetivo de la implementacion

El sprint 1.1, **Spring Templates**, busca DRY con las plantillas de Spring.

Quedaban cuatro copias del mismo trabajo:

- CRUD repetido en cinco repositorios (sesion, get, persist, merge, remove).
- Acceso a Hibernate sin una plantilla unica.
- Ningun cliente HTTP: cada futura llamada REST habria abierto su propio `HttpURLConnection`.
- Ningun canal de eventos: cada alta o baja habria repetido el ciclo JMS de conexion, sesion y productor.

La implementacion introduce:

- **HibernateTemplate** + **DaoTemplate** para el CRUD.
- **RestTemplate** + **RestPlantilla** para HTTP saliente, con un endpoint JSON `/api/ofertas` que el cliente consume.
- **JmsTemplate** + un publicador unico; DaoTemplate avisa despues de cada escritura.

No se cambiaron las URLs de pantalla (`*.do`, `*.pro`, `*.pla`, `*.asig`) ni los JSP.

## 2. Clases modificadas

### Nuevas

- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/DaoTemplate.java`: CRUD generico sobre HibernateTemplate; publica eventos JMS.
- `src/main/java/mx/com/cursodia/javaEE2022/cliente/RestPlantilla.java`: unico GET HTTP; envuelve RestTemplate.
- `src/main/java/mx/com/cursodia/javaEE2022/cliente/RestConsultaException.java`: fallo de consulta REST.
- `src/main/java/mx/com/cursodia/javaEE2022/cliente/OfertaJson.java`: DTO JSON estable para RestTemplate.
- `src/main/java/mx/com/cursodia/javaEE2022/cliente/OfertasRestCliente.java`: arma la URL `/api/ofertas` y delega en RestPlantilla.
- `src/main/java/mx/com/cursodia/javaEE2022/api/JsonUtil.java`: escritura JSON compartida.
- `src/main/java/mx/com/cursodia/javaEE2022/api/ofertas/OfertasApiServlet.java`: GET `/api/ofertas` para que RestTemplate tenga un destino real.
- `src/main/java/mx/com/cursodia/javaEE2022/mensajeria/EventoTiendaPublicador.java`: unico `convertAndSend` sobre JmsTemplate.
- `src/main/java/mx/com/cursodia/javaEE2022/mensajeria/EventoTiendaReceptor.java`: `@JmsListener` de la cola `tienda.eventos`.

### Modificadas

- `pom.xml`: `spring-jms`, `javax.jms-api`, ActiveMQ Classic 5.18.7 y Gson.
- `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`: beans HibernateTemplate, RestTemplate, broker embebido, JmsTemplate y listener factory.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`: hereda DaoTemplate; inyecta publicador JMS.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java`: hereda DaoTemplate; listado ordenado.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java`: hereda DaoTemplate; `buscarTodas`.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java`: hereda DaoTemplate; listado ordenado.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java`: hereda DaoTemplate; `buscarTodas`.
- `src/main/java/pruebas/HibernatePruebas.java`: puede ejercitar RestTemplate si se pasa la URL base de Tomcat.
- `src/main/webapp/WEB-INF/web.xml`: mapea `/api/ofertas`.

### Eliminadas

- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java`: solo entregaba `getCurrentSession()`. DaoTemplate la sustituye.

## 3. Diff: version anterior vs implementacion nueva

### Archivos nuevos

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/DaoTemplate.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;

import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

/**
 * Plantilla DAO generica. Concentra el CRUD que antes se copiaba en cada
 * repositorio: buscarPorId, listar, insertar, actualizar y borrar.
 *
 * El acceso a Hibernate pasa por {@link HibernateTemplate}, la plantilla de
 * Spring que obtiene la sesion de la transaccion en curso, no cierra esa
 * sesion y traduce HibernateException a DataAccessException.
 *
 * Despues de cada escritura publica un evento JMS desde un solo sitio, para
 * que los repositorios concretos no conozcan JmsTemplate.
 *
 * Cada repositorio concreto solo declara su tipo de entidad y, si hace falta,
 * las consultas propias del dominio.
 */
public abstract class DaoTemplate<T>
{
	private final HibernateTemplate plantilla;
	private final Class<T> tipo;
	private final EventoTiendaPublicador publicador;

	protected DaoTemplate(HibernateTemplate plantilla, Class<T> tipo, EventoTiendaPublicador publicador)
	{
		this.plantilla = plantilla;
		this.tipo = tipo;
		this.publicador = publicador;
	}

	public T buscarPorId(int id)
	{
		return plantilla.get(tipo, id);
	}

	/**
	 * Listado por defecto, sin ORDER BY. Los repositorios que necesitan un
	 * orden de pantalla lo redefinen con {@link #listar(String)}.
	 */
	public List<T> buscarTodos()
	{
		return plantilla.loadAll(tipo);
	}

	public void insertar(T entidad)
	{
		plantilla.persist(entidad);
		publicador.publicar("insertar " + tipo.getSimpleName() + ": " + entidad);
	}

	public void actualizar(T entidad)
	{
		plantilla.merge(entidad);
		publicador.publicar("actualizar " + tipo.getSimpleName() + ": " + entidad);
	}

	public boolean borrar(int id)
	{
		T entidad = buscarPorId(id);
		if(entidad == null)
		{
			return false;
		}
		plantilla.delete(entidad);
		publicador.publicar("borrar " + tipo.getSimpleName() + " id=" + id);
		return true;
	}

	@SuppressWarnings("unchecked")
	protected List<T> listar(String hql)
	{
		return (List<T>) plantilla.find(hql);
	}

	@SuppressWarnings("unchecked")
	protected List<T> listar(String hql, String nombreParametro, Object valor)
	{
		return (List<T>) plantilla.findByNamedParam(hql, nombreParametro, valor);
	}

	@SuppressWarnings("unchecked")
	protected List<T> listar(String hql, String[] nombres, Object[] valores)
	{
		return (List<T>) plantilla.findByNamedParam(hql, nombres, valores);
	}

	protected HibernateTemplate plantilla()
	{
		return plantilla;
	}

	protected Class<T> tipo()
	{
		return tipo;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/cliente/RestPlantilla.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.cliente;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Unico punto de llamadas HTTP salientes. Concentra RestTemplate y el
 * manejo de RestClientException para que cada cliente no lo copie.
 */
@Component
public class RestPlantilla
{
	private final RestTemplate restTemplate;

	public RestPlantilla(RestTemplate restTemplate)
	{
		this.restTemplate = restTemplate;
	}

	public <T> T get(String url, Class<T> tipo)
	{
		try
		{
			return restTemplate.getForObject(url, tipo);
		}
		catch(RestClientException e)
		{
			throw new RestConsultaException("Error al consultar " + url, e);
		}
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/cliente/RestConsultaException.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.cliente;

/**
 * Fallo de una consulta HTTP hecha con RestTemplate.
 */
public class RestConsultaException extends RuntimeException
{
	private static final long serialVersionUID = 1L;

	public RestConsultaException(String message, Throwable cause)
	{
		super(message, cause);
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/cliente/OfertaJson.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.cliente;

/**
 * Vista JSON de una oferta. Evita serializar el grafo lazy de Hibernate
 * y deja un contrato estable para RestTemplate.
 */
public class OfertaJson
{
	private int vj_id;
	private String titulo;
	private String proveedor;
	private float vj_precio_compra;
	private float vj_precio_venta;
	private int vj_cantidad;

	public int getVj_id() { return vj_id; }
	public void setVj_id(int vj_id) { this.vj_id = vj_id; }

	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }

	public String getProveedor() { return proveedor; }
	public void setProveedor(String proveedor) { this.proveedor = proveedor; }

	public float getVj_precio_compra() { return vj_precio_compra; }
	public void setVj_precio_compra(float vj_precio_compra) { this.vj_precio_compra = vj_precio_compra; }

	public float getVj_precio_venta() { return vj_precio_venta; }
	public void setVj_precio_venta(float vj_precio_venta) { this.vj_precio_venta = vj_precio_venta; }

	public int getVj_cantidad() { return vj_cantidad; }
	public void setVj_cantidad(int vj_cantidad) { this.vj_cantidad = vj_cantidad; }
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/cliente/OfertasRestCliente.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.cliente;

import org.springframework.stereotype.Component;

/**
 * Cliente de la API de ofertas. Solo arma la URL; el GET y los errores
 * viven en RestPlantilla.
 */
@Component
public class OfertasRestCliente
{
	private final RestPlantilla restPlantilla;

	public OfertasRestCliente(RestPlantilla restPlantilla)
	{
		this.restPlantilla = restPlantilla;
	}

	public OfertaJson[] listar(String baseUrl)
	{
		String raiz = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
		return restPlantilla.get(raiz + "/api/ofertas", OfertaJson[].class);
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/api/JsonUtil.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.api;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

/**
 * Escritura JSON compartida por los servlets de API.
 */
public final class JsonUtil
{
	private static final Gson GSON = new Gson();

	private JsonUtil() {}

	public static void write(HttpServletResponse response, int status, Object body) throws IOException
	{
		response.setStatus(status);
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().write(GSON.toJson(body));
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/api/ofertas/OfertasApiServlet.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.api.ofertas;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.context.support.WebApplicationContextUtils;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.api.JsonUtil;
import mx.com.cursodia.javaEE2022.cliente.OfertaJson;
import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;

/**
 * GET /api/ofertas — listado JSON que consume RestTemplate.
 * El servlet lo crea Tomcat; el servicio sale del contexto de Spring.
 */
public class OfertasApiServlet extends HttpServlet
{
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
	{
		WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
		VideojuegoServicio servicio = contexto.getBean(VideojuegoServicio.class);
		try
		{
			List<OfertaJson> cuerpo = new ArrayList<>();
			for(Videojuego oferta : servicio.buscarTodos())
			{
				cuerpo.add(aJson(oferta));
			}
			JsonUtil.write(response, HttpServletResponse.SC_OK, cuerpo);
		}
		catch(DataBaseException e)
		{
			JsonUtil.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
		}
	}

	private static OfertaJson aJson(Videojuego oferta)
	{
		OfertaJson json = new OfertaJson();
		json.setVj_id(oferta.getVj_id());
		json.setTitulo(oferta.getVideojuegoCatalogo() != null ? oferta.getVideojuegoCatalogo().getCat_vid_nombre() : null);
		json.setProveedor(oferta.getProveedor() != null ? oferta.getProveedor().getCat_prov_nombre() : null);
		json.setVj_precio_compra(oferta.getVj_precio_compra());
		json.setVj_precio_venta(oferta.getVj_precio_venta());
		json.setVj_cantidad(oferta.getVj_cantidad());
		return json;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/mensajeria/EventoTiendaPublicador.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.mensajeria;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

/**
 * Unico punto de publicacion JMS. DaoTemplate avisa aqui despues de cada
 * alta, actualizacion o baja; nadie mas arma un MessageProducer.
 */
@Component
public class EventoTiendaPublicador
{
	public static final String COLA = "tienda.eventos";

	private final JmsTemplate jmsTemplate;

	public EventoTiendaPublicador(JmsTemplate jmsTemplate)
	{
		this.jmsTemplate = jmsTemplate;
	}

	public void publicar(String mensaje)
	{
		jmsTemplate.convertAndSend(mensaje);
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/mensajeria/EventoTiendaReceptor.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.mensajeria;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * Consume la cola de eventos. El contenedor de Spring abre y cierra la
 * sesion JMS; aqui solo se registra el mensaje.
 */
@Component
public class EventoTiendaReceptor
{
	private static final Logger LOG = LogManager.getLogger(EventoTiendaReceptor.class);

	@JmsListener(destination = EventoTiendaPublicador.COLA)
	public void recibir(String mensaje)
	{
		LOG.info("Evento de tienda: {}", mensaje);
	}
}
```

### Archivos modificados

#### `pom.xml`

```diff
--- /tmp/sprint11-base/pom.xml	2026-11-07 17:52:43.554065790 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/pom.xml	2026-12-05 17:07:20.705462764 +0000
@@ -11,6 +11,8 @@
     <maven.compiler.release>11</maven.compiler.release>
     <!-- Spring 5.3: Java 8–17, javax.*. Spring 6 exige Jakarta EE y Java 17+. -->
     <spring.version>5.3.39</spring.version>
+    <!-- ActiveMQ Classic 5.x: Java 11 / javax.jms. ActiveMQ 6 pide Java 17. -->
+    <activemq.version>5.18.7</activemq.version>
   </properties>
   <dependencies>
 	<!-- https://mvnrepository.com/artifact/mysql/mysql-connector-java -->
@@ -81,6 +83,31 @@
 	    <artifactId>spring-tx</artifactId>
 	    <version>${spring.version}</version>
 	</dependency>
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-jms</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>javax.jms</groupId>
+	    <artifactId>javax.jms-api</artifactId>
+	    <version>2.0.1</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.apache.activemq</groupId>
+	    <artifactId>activemq-client</artifactId>
+	    <version>${activemq.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.apache.activemq</groupId>
+	    <artifactId>activemq-broker</artifactId>
+	    <version>${activemq.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>com.google.code.gson</groupId>
+	    <artifactId>gson</artifactId>
+	    <version>2.10.1</version>
+	</dependency>
   </dependencies>
   <build>
     <resources>
```

#### `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java	2026-11-07 17:52:38.700004188 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java	2026-12-05 17:07:23.980514765 +0000
@@ -1,22 +1,35 @@
 package mx.com.cursodia.javaEE2022.config;
 
+import javax.jms.ConnectionFactory;
 import javax.sql.DataSource;
 
+import org.apache.activemq.ActiveMQConnectionFactory;
+import org.apache.activemq.broker.BrokerService;
 import org.hibernate.SessionFactory;
 import org.springframework.context.annotation.Bean;
 import org.springframework.context.annotation.ComponentScan;
 import org.springframework.context.annotation.Configuration;
 import org.springframework.core.io.ClassPathResource;
 import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
+import org.springframework.http.client.SimpleClientHttpRequestFactory;
+import org.springframework.http.converter.json.GsonHttpMessageConverter;
 import org.springframework.jdbc.datasource.DriverManagerDataSource;
+import org.springframework.jms.annotation.EnableJms;
+import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
+import org.springframework.jms.connection.CachingConnectionFactory;
+import org.springframework.jms.core.JmsTemplate;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.orm.hibernate5.HibernateTransactionManager;
 import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
 import org.springframework.transaction.annotation.EnableTransactionManagement;
+import org.springframework.web.client.RestTemplate;
+
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 /**
- * Raiz del contenedor de Spring. Sustituye al singleton estatico de
- * HibernateHelper: el DataSource, el SessionFactory y las transacciones nacen
- * aqui y se inyectan en repositorios y servicios.
+ * Raiz del contenedor de Spring. El DataSource, el SessionFactory, las
+ * plantillas (HibernateTemplate, RestTemplate, JmsTemplate) y las
+ * transacciones nacen aqui y se inyectan donde hacen falta.
  *
  * HibernateTransactionManager exige un javax.sql.DataSource. Las propiedades
  * connection.* de hibernate.cfg.xml usan DriverManagerConnectionProvider, que
@@ -26,9 +39,12 @@
 @ComponentScan(basePackages = {
 		"mx.com.cursodia.javaEE2022.acciones",
 		"mx.com.cursodia.javaEE2022.repositorio",
-		"mx.com.cursodia.javaEE2022.servicio"
+		"mx.com.cursodia.javaEE2022.servicio",
+		"mx.com.cursodia.javaEE2022.cliente",
+		"mx.com.cursodia.javaEE2022.mensajeria"
 })
 @EnableTransactionManagement
+@EnableJms
 public class AppConfig
 {
 	@Bean
@@ -51,6 +67,16 @@
 		return factory;
 	}
 
+	/**
+	 * Plantilla de acceso a Hibernate. DaoTemplate la recibe por constructor
+	 * y concentra ahi el CRUD.
+	 */
+	@Bean
+	public HibernateTemplate hibernateTemplate(SessionFactory sessionFactory)
+	{
+		return new HibernateTemplate(sessionFactory);
+	}
+
 	@Bean
 	public HibernateTransactionManager transactionManager(SessionFactory sessionFactory, DataSource dataSource)
 	{
@@ -65,4 +91,62 @@
 	{
 		return new PersistenceExceptionTranslationPostProcessor();
 	}
+
+	/**
+	 * Cliente HTTP de Spring. Timeouts fijos y conversion JSON con Gson,
+	 * para que ningun cliente arme su propio HttpURLConnection.
+	 */
+	@Bean
+	public RestTemplate restTemplate()
+	{
+		SimpleClientHttpRequestFactory peticiones = new SimpleClientHttpRequestFactory();
+		peticiones.setConnectTimeout(3000);
+		peticiones.setReadTimeout(5000);
+		RestTemplate restTemplate = new RestTemplate(peticiones);
+		restTemplate.getMessageConverters().add(0, new GsonHttpMessageConverter());
+		return restTemplate;
+	}
+
+	/**
+	 * Broker JMS embebido en el mismo JVM. El transporte vm:// evita abrir
+	 * el puerto 61616 y no exige un ActiveMQ instalado aparte.
+	 */
+	@Bean(initMethod = "start", destroyMethod = "stop")
+	public BrokerService brokerService() throws Exception
+	{
+		BrokerService broker = new BrokerService();
+		broker.setBrokerName("tienda-broker");
+		broker.setPersistent(false);
+		broker.setUseJmx(false);
+		return broker;
+	}
+
+	@Bean(destroyMethod = "destroy")
+	public ConnectionFactory connectionFactory(BrokerService brokerService)
+	{
+		ActiveMQConnectionFactory amq = new ActiveMQConnectionFactory("vm://tienda-broker");
+		CachingConnectionFactory cache = new CachingConnectionFactory(amq);
+		cache.setSessionCacheSize(10);
+		return cache;
+	}
+
+	/**
+	 * Plantilla JMS. El destino por defecto es la cola de eventos de la
+	 * tienda; el publicador solo llama convertAndSend.
+	 */
+	@Bean
+	public JmsTemplate jmsTemplate(ConnectionFactory connectionFactory)
+	{
+		JmsTemplate jmsTemplate = new JmsTemplate(connectionFactory);
+		jmsTemplate.setDefaultDestinationName(EventoTiendaPublicador.COLA);
+		return jmsTemplate;
+	}
+
+	@Bean
+	public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(ConnectionFactory connectionFactory)
+	{
+		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
+		factory.setConnectionFactory(connectionFactory);
+		return factory;
+	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java	2026-11-07 16:45:15.412255628 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java	2026-12-05 17:07:33.311662634 +0000
@@ -2,34 +2,23 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 @Repository
-public class VideojuegoRepositorio extends RepositorioHibernate
+public class VideojuegoRepositorio extends DaoTemplate<Videojuego>
 {
-	public VideojuegoRepositorio(SessionFactory sessionFactory)
+	public VideojuegoRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
 	{
-		super(sessionFactory);
-	}
-
-	public List<Videojuego> buscarTodos()
-	{
-		return session().createQuery("FROM Videojuego", Videojuego.class).list();
-	}
-
-	public Videojuego buscarPorId(int id)
-	{
-		return session().get(Videojuego.class, id);
+		super(plantilla, Videojuego.class, publicador);
 	}
 
 	public List<Videojuego> filtrarPorProveedor(int cat_prov_id)
 	{
-		return session().createQuery("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", Videojuego.class)
-				.setParameter("idProv", cat_prov_id)
-				.list();
+		return listar("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", "idProv", cat_prov_id);
 	}
 
 	/**
@@ -45,30 +34,6 @@
 				+ "            WHERE pp.proveedor = v.proveedor "
 				+ "            AND pp.plataforma = v.videojuegoCatalogo.plataforma) "
 				+ "ORDER BY v.vj_precio_compra ASC";
-		return session().createQuery(hql, Videojuego.class)
-				.setParameter("catVidId", cat_vid_id)
-				.setParameter("cantidad", cantidadRequerida)
-				.list();
-	}
-
-	public void insertar(Videojuego oferta)
-	{
-		session().persist(oferta);
-	}
-
-	public void actualizar(Videojuego oferta)
-	{
-		session().merge(oferta);
-	}
-
-	public boolean borrar(int id)
-	{
-		Videojuego v = session().get(Videojuego.class, id);
-		if(v == null)
-		{
-			return false;
-		}
-		session().remove(v);
-		return true;
+		return listar(hql, new String[] {"catVidId", "cantidad"}, new Object[] {cat_vid_id, cantidadRequerida});
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java	2026-11-07 16:45:17.722284789 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java	2026-12-05 17:07:33.860671322 +0000
@@ -2,47 +2,23 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 @Repository
-public class ProveedorRepositorio extends RepositorioHibernate
+public class ProveedorRepositorio extends DaoTemplate<Proveedor>
 {
-	public ProveedorRepositorio(SessionFactory sessionFactory)
+	public ProveedorRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
 	{
-		super(sessionFactory);
+		super(plantilla, Proveedor.class, publicador);
 	}
 
+	@Override
 	public List<Proveedor> buscarTodos()
 	{
-		return session().createQuery("FROM Proveedor ORDER BY cat_prov_nombre", Proveedor.class).list();
-	}
-
-	public Proveedor buscarPorId(int id)
-	{
-		return session().get(Proveedor.class, id);
-	}
-
-	public void insertar(Proveedor proveedor)
-	{
-		session().persist(proveedor);
-	}
-
-	public void actualizar(Proveedor proveedor)
-	{
-		session().merge(proveedor);
-	}
-
-	public boolean borrar(int id)
-	{
-		Proveedor p = session().get(Proveedor.class, id);
-		if(p == null)
-		{
-			return false;
-		}
-		session().remove(p);
-		return true;
+		return listar("FROM Proveedor ORDER BY cat_prov_nombre");
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java	2026-11-07 16:45:19.956313000 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java	2026-12-05 17:07:34.363679279 +0000
@@ -2,47 +2,22 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 @Repository
-public class PlataformaRepositorio extends RepositorioHibernate
+public class PlataformaRepositorio extends DaoTemplate<Plataforma>
 {
-	public PlataformaRepositorio(SessionFactory sessionFactory)
+	public PlataformaRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
 	{
-		super(sessionFactory);
+		super(plantilla, Plataforma.class, publicador);
 	}
 
 	public List<Plataforma> buscarTodas()
 	{
-		return session().createQuery("FROM Plataforma ORDER BY cat_pla_nombre", Plataforma.class).list();
-	}
-
-	public Plataforma buscarPorId(int id)
-	{
-		return session().get(Plataforma.class, id);
-	}
-
-	public void insertar(Plataforma plataforma)
-	{
-		session().persist(plataforma);
-	}
-
-	public void actualizar(Plataforma plataforma)
-	{
-		session().merge(plataforma);
-	}
-
-	public boolean borrar(int id)
-	{
-		Plataforma p = session().get(Plataforma.class, id);
-		if(p == null)
-		{
-			return false;
-		}
-		session().remove(p);
-		return true;
+		return listar("FROM Plataforma ORDER BY cat_pla_nombre");
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java	2026-11-07 16:45:22.349343230 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java	2026-12-05 17:07:34.896687710 +0000
@@ -2,47 +2,23 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 @Repository
-public class VideojuegoCatalogoRepositorio extends RepositorioHibernate
+public class VideojuegoCatalogoRepositorio extends DaoTemplate<VideojuegoCatalogo>
 {
-	public VideojuegoCatalogoRepositorio(SessionFactory sessionFactory)
+	public VideojuegoCatalogoRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
 	{
-		super(sessionFactory);
+		super(plantilla, VideojuegoCatalogo.class, publicador);
 	}
 
+	@Override
 	public List<VideojuegoCatalogo> buscarTodos()
 	{
-		return session().createQuery("FROM VideojuegoCatalogo ORDER BY cat_vid_nombre", VideojuegoCatalogo.class).list();
-	}
-
-	public VideojuegoCatalogo buscarPorId(int id)
-	{
-		return session().get(VideojuegoCatalogo.class, id);
-	}
-
-	public void insertar(VideojuegoCatalogo catalogo)
-	{
-		session().persist(catalogo);
-	}
-
-	public void actualizar(VideojuegoCatalogo catalogo)
-	{
-		session().merge(catalogo);
-	}
-
-	public boolean borrar(int id)
-	{
-		VideojuegoCatalogo v = session().get(VideojuegoCatalogo.class, id);
-		if(v == null)
-		{
-			return false;
-		}
-		session().remove(v);
-		return true;
+		return listar("FROM VideojuegoCatalogo ORDER BY cat_vid_nombre");
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java	2026-11-07 16:45:24.350368518 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java	2026-12-05 17:07:35.426696092 +0000
@@ -2,37 +2,22 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
+import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;
 
 @Repository
-public class ProveedorPlataformaRepositorio extends RepositorioHibernate
+public class ProveedorPlataformaRepositorio extends DaoTemplate<ProveedorPlataforma>
 {
-	public ProveedorPlataformaRepositorio(SessionFactory sessionFactory)
+	public ProveedorPlataformaRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
 	{
-		super(sessionFactory);
+		super(plantilla, ProveedorPlataforma.class, publicador);
 	}
 
 	public List<ProveedorPlataforma> buscarTodas()
 	{
-		return session().createQuery("FROM ProveedorPlataforma", ProveedorPlataforma.class).list();
-	}
-
-	public void insertar(ProveedorPlataforma asignacion)
-	{
-		session().persist(asignacion);
-	}
-
-	public boolean borrar(int id)
-	{
-		ProveedorPlataforma pp = session().get(ProveedorPlataforma.class, id);
-		if(pp == null)
-		{
-			return false;
-		}
-		session().remove(pp);
-		return true;
+		return buscarTodos();
 	}
 }
```

#### `src/main/java/pruebas/HibernatePruebas.java`

```diff
--- /tmp/sprint11-base/src/main/java/pruebas/HibernatePruebas.java	2026-11-07 16:50:29.132297253 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/pruebas/HibernatePruebas.java	2026-12-05 17:07:38.048737541 +0000
@@ -7,6 +7,8 @@
 import org.springframework.transaction.support.TransactionTemplate;
 
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
+import mx.com.cursodia.javaEE2022.cliente.OfertaJson;
+import mx.com.cursodia.javaEE2022.cliente.OfertasRestCliente;
 import mx.com.cursodia.javaEE2022.config.AppConfig;
 import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
@@ -23,6 +25,7 @@
 {
 	private VideojuegoServicio videojuegoServicio;
 	private TransactionTemplate transaccion;
+	private OfertasRestCliente ofertasRestCliente;
 
 	public static void main(String[] args)
 	{
@@ -31,8 +34,13 @@
 			HibernatePruebas hp = new HibernatePruebas();
 			hp.videojuegoServicio = contexto.getBean(VideojuegoServicio.class);
 			hp.transaccion = new TransactionTemplate(contexto.getBean(PlatformTransactionManager.class));
+			hp.ofertasRestCliente = contexto.getBean(OfertasRestCliente.class);
 			hp.mostrarOfertas();
 			hp.probarReglaDeDecision();
+			if(args.length > 0)
+			{
+				hp.probarRestTemplate(args[0]);
+			}
 		}
 	}
 
@@ -74,4 +82,25 @@
 			}
 		});
 	}
+
+	/** Si Tomcat ya sirve la app, args[0] es la URL base, p.ej. http://localhost:8080/TiendaVideojuegos */
+	private void probarRestTemplate(String baseUrl)
+	{
+		try
+		{
+			OfertaJson[] ofertas = ofertasRestCliente.listar(baseUrl);
+			if(ofertas == null)
+			{
+				return;
+			}
+			for(OfertaJson oferta : ofertas)
+			{
+				System.out.println(oferta.getVj_id() + " " + oferta.getTitulo());
+			}
+		}
+		catch(Exception e)
+		{
+			System.out.println(e.getMessage());
+		}
+	}
 }
```

#### `src/main/webapp/WEB-INF/web.xml`

```diff
--- /tmp/sprint11-base/src/main/webapp/WEB-INF/web.xml	2026-11-07 16:45:04.760121302 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/webapp/WEB-INF/web.xml	2026-12-05 17:07:36.095706671 +0000
@@ -72,4 +72,14 @@
   	<servlet-name>ControladorAsignaciones</servlet-name>
   	<url-pattern>*.asig</url-pattern>
   </servlet-mapping>
+
+  <!-- API JSON de ofertas. RestTemplate la consume desde OfertasRestCliente. -->
+  <servlet>
+  	<servlet-name>OfertasApiServlet</servlet-name>
+  	<servlet-class>mx.com.cursodia.javaEE2022.api.ofertas.OfertasApiServlet</servlet-class>
+  </servlet>
+  <servlet-mapping>
+  	<servlet-name>OfertasApiServlet</servlet-name>
+  	<url-pattern>/api/ofertas</url-pattern>
+  </servlet-mapping>
 </web-app>
```

### Archivos eliminados

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java`

Baja. Contenido que se quito:

```java
package mx.com.cursodia.javaEE2022.repositorio;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

/**
 * Base de los repositorios. La sesion es la que Spring abrio para la
 * transaccion en curso (o la del filtro Open Session in View). Nadie la
 * cierra aqui: el contenedor la cierra al terminar la peticion.
 */
abstract class RepositorioHibernate
{
	private final SessionFactory sessionFactory;

	protected RepositorioHibernate(SessionFactory sessionFactory)
	{
		this.sessionFactory = sessionFactory;
	}

	protected Session session()
	{
		return sessionFactory.getCurrentSession();
	}
}
```

## 4. Ganancia por clase modificada

- **DaoTemplate**: un solo CRUD y un solo aviso JMS despues de escribir. Los repositorios dejan de copiar `get`/`persist`/`merge`/`remove` y no conocen JmsTemplate.
- **HibernateTemplate** (bean en AppConfig): sesion de la transaccion, traduccion a DataAccessException y callbacks HQL en un objeto reutilizable.
- **RestPlantilla**: un solo GET y un solo `catch` de `RestClientException`. Un cliente nuevo no reabre timeouts ni converters.
- **RestConsultaException**: el fallo HTTP tiene un tipo propio; no se disfraza de error de base de datos.
- **OfertaJson**: contrato JSON plano. RestTemplate no serializa el grafo lazy de Hibernate.
- **OfertasRestCliente**: solo concatena `/api/ofertas`. El transporte vive en RestPlantilla.
- **JsonUtil**: un Gson y un content-type para cualquier servlet JSON.
- **OfertasApiServlet**: destino real de RestTemplate. Lee el servicio de Spring; no abre Session a mano.
- **EventoTiendaPublicador**: un `convertAndSend`. El destino por defecto ya esta en JmsTemplate.
- **EventoTiendaReceptor**: el contenedor JMS recibe; la app solo registra el evento.
- **pom.xml**: declara JMS, ActiveMQ Classic (Java 11 / javax.jms) y Gson. Sin esas piezas RestTemplate no habla JSON y JmsTemplate no tiene broker.
- **AppConfig**: las tres plantillas nacen una vez. El broker `vm://tienda-broker` no exige ActiveMQ instalado ni el puerto 61616. `CachingConnectionFactory` evita abrir conexion JMS en cada envio.
- **VideojuegoRepositorio / ProveedorRepositorio / PlataformaRepositorio / VideojuegoCatalogoRepositorio / ProveedorPlataformaRepositorio**: quedan las consultas de dominio. El CRUD y el evento salen heredados.
- **HibernatePruebas**: ademas del servicio, puede pedir `/api/ofertas` con RestTemplate si Tomcat esta arriba.
- **web.xml**: publica el JSON que el cliente REST consume. El filtro Open Session in View cubre esa ruta.
- **RepositorioHibernate**: sobra; entregar `Session` obligaba a repetir el CRUD.

## 5. Resumen global del proyecto

La tienda queda con las plantillas de Spring pedidas para este sprint:

- HibernateTemplate detras de DaoTemplate, para persistencia DRY.
- RestTemplate detras de RestPlantilla, para HTTP DRY y un listado JSON de ofertas.
- JmsTemplate detras de EventoTiendaPublicador, para avisar cada escritura sin repetir el ciclo JMS.

Mantenibilidad: un cambio de CRUD, de timeout HTTP o de cola se hace en un sitio. El arranque del contexto crea las tres plantillas; la prueba local publico un evento y el listener lo recibio. Las pantallas JSP y las URLs de siempre siguen iguales. Un modulo nuevo reutiliza DaoTemplate, RestPlantilla o el publicador en lugar de copiar boilerplate.

Verificacion: `mvn compile` termina bien. El contexto de `AppConfig` arranca, resuelve HibernateTemplate, RestTemplate y JmsTemplate, y `EventoTiendaReceptor` registra `arranque de plantillas`.
