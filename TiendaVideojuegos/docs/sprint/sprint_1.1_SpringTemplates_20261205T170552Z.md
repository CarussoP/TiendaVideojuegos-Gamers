# Sprint 1.1 — SpringTemplates

Fecha UTC: 20261205T170552Z

Base de comparacion: estado del working tree al cerrar el sprint 1 (Spring Framework), capturado antes de implementar DaoTemplate. `git HEAD` sigue siendo el respaldo `0.1.0` y mezclaria el sprint 1 con este; por eso el diff de este reporte es contra esa foto previa, no contra `git show HEAD`.

## 1. Objetivo de la implementacion

El sprint 1 dejo cinco repositorios que repetian el mismo CRUD sobre `Session`: `get`, `persist`, `merge`, `remove` y el `if` de "si no existe, no borres". Esa copia era el punto mas fragil del DRY: un cambio de semantica de borrado o de alta habia que hacerlo cinco veces.

El objetivo de este sprint, titulado **Spring Templates**, fue introducir un **DaoTemplate** generico apoyado en `HibernateTemplate` de Spring. El CRUD comun vive en un solo lugar. Cada repositorio concreto se queda con su tipo de entidad y con las consultas propias del dominio (orden de listado, filtro por proveedor, regla de decision).

No se cambiaron URLs (`*.do`, `*.pro`, `*.pla`, `*.asig`), JSP, servicios ni el contrato de las acciones.

## 2. Clases modificadas

### Nuevas

- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/DaoTemplate.java`: plantilla DAO generica; CRUD comun sobre HibernateTemplate.

### Modificadas

- `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`: publica el bean `hibernateTemplate` que DaoTemplate inyecta.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`: hereda el CRUD; conserva filtro por proveedor y regla de decision.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java`: hereda el CRUD; solo redefine el listado ordenado.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java`: hereda el CRUD; `buscarTodas` queda como listado ordenado.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java`: hereda el CRUD; solo redefine el listado ordenado.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java`: hereda el CRUD; `buscarTodas` reutiliza `buscarTodos`.

### Eliminadas

- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java`: base que solo entregaba `getCurrentSession()`. DaoTemplate la sustituye.

## 3. Diff: version anterior vs implementacion nueva

### Archivos nuevos

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/DaoTemplate.java`

Alta. Contenido:

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;

/**
 * Plantilla DAO generica. Concentra el CRUD que antes se copiaba en cada
 * repositorio: buscarPorId, listar, insertar, actualizar y borrar.
 *
 * El acceso a Hibernate pasa por {@link HibernateTemplate}, la plantilla de
 * Spring que obtiene la sesion de la transaccion en curso, no cierra esa
 * sesion y traduce HibernateException a DataAccessException.
 *
 * Cada repositorio concreto solo declara su tipo de entidad y, si hace falta,
 * las consultas propias del dominio.
 */
public abstract class DaoTemplate<T>
{
	private final HibernateTemplate plantilla;
	private final Class<T> tipo;

	protected DaoTemplate(HibernateTemplate plantilla, Class<T> tipo)
	{
		this.plantilla = plantilla;
		this.tipo = tipo;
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
	}

	public void actualizar(T entidad)
	{
		plantilla.merge(entidad);
	}

	public boolean borrar(int id)
	{
		T entidad = buscarPorId(id);
		if(entidad == null)
		{
			return false;
		}
		plantilla.delete(entidad);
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

### Archivos modificados

#### `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java	2026-11-07 17:52:38.700004188 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java	2026-12-05 17:05:27.718633753 +0000
@@ -9,14 +9,15 @@
 import org.springframework.core.io.ClassPathResource;
 import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
 import org.springframework.jdbc.datasource.DriverManagerDataSource;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.orm.hibernate5.HibernateTransactionManager;
 import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
 import org.springframework.transaction.annotation.EnableTransactionManagement;
 
 /**
  * Raiz del contenedor de Spring. Sustituye al singleton estatico de
- * HibernateHelper: el DataSource, el SessionFactory y las transacciones nacen
- * aqui y se inyectan en repositorios y servicios.
+ * HibernateHelper: el DataSource, el SessionFactory, HibernateTemplate y las
+ * transacciones nacen aqui y se inyectan en repositorios y servicios.
  *
  * HibernateTransactionManager exige un javax.sql.DataSource. Las propiedades
  * connection.* de hibernate.cfg.xml usan DriverManagerConnectionProvider, que
@@ -51,6 +52,16 @@
 		return factory;
 	}
 
+	/**
+	 * Plantilla de acceso a Hibernate. Los repositorios la reciben por
+	 * constructor y delegan en ella el CRUD comun (DaoTemplate).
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
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`

```diff
--- /tmp/sprint11-base/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java	2026-11-07 16:45:15.412255628 +0000
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java	2026-12-05 17:05:24.753584764 +0000
@@ -2,34 +2,22 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
 
 @Repository
-public class VideojuegoRepositorio extends RepositorioHibernate
+public class VideojuegoRepositorio extends DaoTemplate<Videojuego>
 {
-	public VideojuegoRepositorio(SessionFactory sessionFactory)
+	public VideojuegoRepositorio(HibernateTemplate plantilla)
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
+		super(plantilla, Videojuego.class);
 	}
 
 	public List<Videojuego> filtrarPorProveedor(int cat_prov_id)
 	{
-		return session().createQuery("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", Videojuego.class)
-				.setParameter("idProv", cat_prov_id)
-				.list();
+		return listar("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", "idProv", cat_prov_id);
 	}
 
 	/**
@@ -45,30 +33,6 @@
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
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java	2026-12-05 17:05:25.316594071 +0000
@@ -2,47 +2,22 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 
 @Repository
-public class ProveedorRepositorio extends RepositorioHibernate
+public class ProveedorRepositorio extends DaoTemplate<Proveedor>
 {
-	public ProveedorRepositorio(SessionFactory sessionFactory)
+	public ProveedorRepositorio(HibernateTemplate plantilla)
 	{
-		super(sessionFactory);
+		super(plantilla, Proveedor.class);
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
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java	2026-12-05 17:05:25.619599078 +0000
@@ -2,47 +2,21 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
 
 @Repository
-public class PlataformaRepositorio extends RepositorioHibernate
+public class PlataformaRepositorio extends DaoTemplate<Plataforma>
 {
-	public PlataformaRepositorio(SessionFactory sessionFactory)
+	public PlataformaRepositorio(HibernateTemplate plantilla)
 	{
-		super(sessionFactory);
+		super(plantilla, Plataforma.class);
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
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java	2026-12-05 17:05:26.059606350 +0000
@@ -2,47 +2,22 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
 
 @Repository
-public class VideojuegoCatalogoRepositorio extends RepositorioHibernate
+public class VideojuegoCatalogoRepositorio extends DaoTemplate<VideojuegoCatalogo>
 {
-	public VideojuegoCatalogoRepositorio(SessionFactory sessionFactory)
+	public VideojuegoCatalogoRepositorio(HibernateTemplate plantilla)
 	{
-		super(sessionFactory);
+		super(plantilla, VideojuegoCatalogo.class);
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
+++ /home/carusso/openclaw-home/Projects/Java_Projects/VideojuegosRefactorized/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java	2026-12-05 17:05:26.503613685 +0000
@@ -2,37 +2,21 @@
 
 import java.util.List;
 
-import org.hibernate.SessionFactory;
+import org.springframework.orm.hibernate5.HibernateTemplate;
 import org.springframework.stereotype.Repository;
 
 import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
 
 @Repository
-public class ProveedorPlataformaRepositorio extends RepositorioHibernate
+public class ProveedorPlataformaRepositorio extends DaoTemplate<ProveedorPlataforma>
 {
-	public ProveedorPlataformaRepositorio(SessionFactory sessionFactory)
+	public ProveedorPlataformaRepositorio(HibernateTemplate plantilla)
 	{
-		super(sessionFactory);
+		super(plantilla, ProveedorPlataforma.class);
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

- **DaoTemplate**: un solo CRUD. Alta, lectura por id, actualizacion y baja dejan de copiarse. `HibernateTemplate` concentra sesion, conversion de excepciones y callbacks HQL (`find`, `findByNamedParam`, `loadAll`).
- **AppConfig**: el contenedor crea una sola `HibernateTemplate` ligada al `SessionFactory`. Los repositorios ya no piden la fabrica de sesion; piden la plantilla.
- **VideojuegoRepositorio**: el CRUD sale de la clase. Quedan las dos consultas que si son del dominio: filtro por proveedor y regla de decision.
- **ProveedorRepositorio**: queda el `ORDER BY` del listado. El resto lo hereda.
- **PlataformaRepositorio**: igual, con `buscarTodas` como fachada del listado ordenado que el servicio ya llamaba.
- **VideojuegoCatalogoRepositorio**: igual, listado ordenado por nombre de titulo.
- **ProveedorPlataformaRepositorio**: el listado sin orden reutiliza `buscarTodos` de la plantilla. No hay que reescribir `persist` ni `borrar`.
- **RepositorioHibernate**: desaparece porque ya no aporta. Entregar `Session` obligaba a cada hijo a repetir el CRUD.

## 5. Resumen global del proyecto

La capa de persistencia queda alineada con el patron Template de Spring: el algoritmo de acceso a datos (obtener sesion, ejecutar, traducir error) vive en `HibernateTemplate`/`DaoTemplate`, y cada repositorio solo aporta lo que cambia.

Eso mejora mantenibilidad: un cambio en como se borra o se da de alta una entidad se hace una vez. Reduce el riesgo de que un repositorio se desvie (por ejemplo, olvidar el `null` antes de `remove`). Conserva transacciones declarativas, Open Session in View y el contrato de los servicios. Un catalogo nuevo se agrega extendiendo `DaoTemplate<T>` y, si hace falta, una consulta propia; no se vuelve a escribir el CRUD.

Verificacion: `mvn compile` termina bien.

