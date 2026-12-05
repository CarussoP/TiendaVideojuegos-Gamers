# Sprint 1 — SpringFramework

Fecha UTC: 20261205T164820Z

Base de comparacion: `git show HEAD:<ruta>` contra el working tree. Diffs reales de `git diff HEAD`.

## 1. Objetivo de la implementacion

Introducir Spring Framework en la tienda para que el contenedor cree las acciones, administre el `SessionFactory` de Hibernate y sea dueno de las transacciones.

Antes, cada bean abria su propia sesion contra un `SessionFactory` estatico (`HibernateHelper`), las acciones se instanciaban con reflection y no habia inyeccion de dependencias. El objetivo del sprint fue desacoplar persistencia, casos de uso y capa web sin cambiar las URLs (`*.do`, `*.pro`, `*.pla`, `*.asig`) ni los JSP.

Durante el sprint tambien se alineo el build a Java 11 (Tomcat 9) y se corrigio el arranque: `HibernateTransactionManager` requiere un `javax.sql.DataSource`, no el `DriverManagerConnectionProvider` de las propiedades `connection.*` de Hibernate.

## 2. Clases modificadas

### Modificadas

- `pom.xml`: Dependencias de Spring 5.3, target Java 11 y empaquetado de XML de Hibernate.
- `src/main/java/hibernate.cfg.xml`: Configuracion Hibernate: conexion pasa a Spring; queda dialecto, SQL y mapeos.
- `src/main/webapp/WEB-INF/web.xml`: Arranca el contexto Spring y el filtro Open Session in View.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java`: Entidad de oferta; perdio persistencia estatica.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java`: Entidad de proveedor; perdio persistencia estatica.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java`: Entidad de plataforma; perdio persistencia estatica.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java`: Entidad de asignacion; perdio persistencia estatica.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java`: Entidad de catalogo; perdio persistencia estatica.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java`: Resolver de acciones: de reflection a getBean de Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java`: Mensaje alineado al fallo del contenedor Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java`: Fachada del dominio *.do; pide la accion al ApplicationContext.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java`: Fachada del dominio *.pro.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java`: Fachada del dominio *.pla.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java`: Fachada del dominio *.asig.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java`: Front controller *.do; lee el WebApplicationContext.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java`: Front controller *.pro.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java`: Front controller *.pla.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java`: Front controller *.asig.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java`: Accion MostrarVideojuegosAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java`: Accion InsertarVideojuegoAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java`: Accion ModificarVideojuegoAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java`: Accion BorrarVideojuegoAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java`: Accion BuscarProveedoresParaSurtirAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java`: Accion FiltrarVideojuegosPorProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java`: Accion FormularioEditarVideojuegoAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java`: Accion FormularioInsertarVideojuegoAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java`: Accion MostrarProveedoresAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java`: Accion InsertarProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java`: Accion ModificarProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java`: Accion BorrarProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java`: Accion FormularioEditarProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java`: Accion FormularioInsertarProveedorAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java`: Accion MostrarPlataformasAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java`: Accion InsertarPlataformaAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java`: Accion ModificarPlataformaAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java`: Accion BorrarPlataformaAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java`: Accion FormularioEditarPlataformaAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java`: Accion FormularioInsertarPlataformaAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java`: Accion MostrarAsignacionesAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java`: Accion InsertarAsignacionAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java`: Accion BorrarAsignacionAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java`: Accion FormularioInsertarAsignacionAccion: paso a @Component y recibe servicios por constructor.
- `src/main/java/pruebas/HibernatePruebas.java`: Prueba de consola; ahora arranca AppConfig y usa VideojuegoServicio.

### Nuevas

- `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`: Raiz del contenedor: DataSource, SessionFactory y transacciones.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java`: Base comun: getCurrentSession().
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`: Acceso a datos de ofertas y regla de decision.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java`: CRUD de proveedores.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java`: CRUD de plataformas.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java`: CRUD del catalogo de titulos.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java`: CRUD de asignaciones proveedor-plataforma.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/SoporteServicio.java`: Traduce fallos de persistencia a DataBaseException.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoServicio.java`: Caso de uso transaccional de ofertas.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/ProveedorServicio.java`: Caso de uso transaccional de proveedores.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/PlataformaServicio.java`: Caso de uso transaccional de plataformas.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoCatalogoServicio.java`: Caso de uso transaccional del catalogo.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/AsignacionServicio.java`: Caso de uso transaccional de asignaciones.
- `docs/IMPLEMENTACION_SPRING.md`: Reporte previo de la implementacion de Spring.

### Eliminadas

- `src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java`: Singleton estatico de SessionFactory, eliminado.

## 3. Diff: version anterior vs implementacion nueva

### Archivos modificados

#### `pom.xml`

```diff
diff --git a/TiendaVideojuegos/pom.xml b/TiendaVideojuegos/pom.xml
index f7b5ece..b6b599b 100644
--- a/TiendaVideojuegos/pom.xml
+++ b/TiendaVideojuegos/pom.xml
@@ -6,6 +6,12 @@
   <packaging>war</packaging>
   <name>Tienda de Videojuegos</name>
   <description>Proyecto Realizado para JavaEE 2022 — respaldo 0.1.0-20260815T175153Z</description>
+  <properties>
+    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
+    <maven.compiler.release>11</maven.compiler.release>
+    <!-- Spring 5.3: Java 8–17, javax.*. Spring 6 exige Jakarta EE y Java 17+. -->
+    <spring.version>5.3.39</spring.version>
+  </properties>
   <dependencies>
 	<!-- https://mvnrepository.com/artifact/mysql/mysql-connector-java -->
 	<dependency>
@@ -49,14 +55,51 @@
 	    <artifactId>jaxb-runtime</artifactId>
 	    <version>2.3.9</version>
 	</dependency>
+
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-context</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-web</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-orm</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-jdbc</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
+	<dependency>
+	    <groupId>org.springframework</groupId>
+	    <artifactId>spring-tx</artifactId>
+	    <version>${spring.version}</version>
+	</dependency>
   </dependencies>
   <build>
+    <resources>
+      <resource>
+        <directory>src/main/resources</directory>
+      </resource>
+      <resource>
+        <directory>src/main/java</directory>
+        <excludes>
+          <exclude>**/*.java</exclude>
+        </excludes>
+      </resource>
+    </resources>
     <plugins>
       <plugin>
         <artifactId>maven-compiler-plugin</artifactId>
         <version>3.8.1</version>
         <configuration>
-          <release>16</release>
+          <release>${maven.compiler.release}</release>
         </configuration>
       </plugin>
       <plugin>
```

#### `src/main/java/hibernate.cfg.xml`

```diff
diff --git a/TiendaVideojuegos/src/main/java/hibernate.cfg.xml b/TiendaVideojuegos/src/main/java/hibernate.cfg.xml
index 018a105..62a353c 100644
--- a/TiendaVideojuegos/src/main/java/hibernate.cfg.xml
+++ b/TiendaVideojuegos/src/main/java/hibernate.cfg.xml
@@ -1,13 +1,10 @@
 <?xml version="1.0" encoding="UTF-8"?>
 <hibernate-configuration>
 <session-factory>
-<property name="connection.driver_class">com.mysql.cj.jdbc.Driver</property>
-<property name="connection.url">jdbc:mysql://localhost/gamers?serverTimezone=UTC</property>
-<property name="connection.username">root</property>
-<property name="connection.password"></property>
-<property name="connection.pool_size">5</property>
+<!-- La conexion JDBC la aporta Spring (AppConfig.dataSource). Aqui solo quedan dialecto, SQL y mapeos. -->
 <property name="dialect">org.hibernate.dialect.MySQL5Dialect</property>
 <property name="show_sql">true</property>
+<property name="hibernate.current_session_context_class">org.springframework.orm.hibernate5.SpringSessionContext</property>
 <mapping resource="mx/com/cursodia/javaEE2022/Beans/Plataforma.xml"/>
 <mapping resource="mx/com/cursodia/javaEE2022/Beans/Proveedor.xml"/>
 <mapping resource="mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.xml"/>
```

#### `src/main/webapp/WEB-INF/web.xml`

```diff
diff --git a/TiendaVideojuegos/src/main/webapp/WEB-INF/web.xml b/TiendaVideojuegos/src/main/webapp/WEB-INF/web.xml
index c52a46e..afbf020 100644
--- a/TiendaVideojuegos/src/main/webapp/WEB-INF/web.xml
+++ b/TiendaVideojuegos/src/main/webapp/WEB-INF/web.xml
@@ -1,6 +1,29 @@
 <?xml version="1.0" encoding="UTF-8"?>
 <web-app xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns="http://xmlns.jcp.org/xml/ns/javaee" xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee http://xmlns.jcp.org/xml/ns/javaee/web-app_3_1.xsd" version="3.1">
   <display-name>TiendaVideojuegos</display-name>
+
+  <context-param>
+    <param-name>contextClass</param-name>
+    <param-value>org.springframework.web.context.support.AnnotationConfigWebApplicationContext</param-value>
+  </context-param>
+  <context-param>
+    <param-name>contextConfigLocation</param-name>
+    <param-value>mx.com.cursodia.javaEE2022.config.AppConfig</param-value>
+  </context-param>
+  <listener>
+    <listener-class>org.springframework.web.context.ContextLoaderListener</listener-class>
+  </listener>
+
+  <!-- Mantiene la sesion de Hibernate abierta hasta que el JSP termina de renderizar asociaciones lazy. -->
+  <filter>
+    <filter-name>openSessionInView</filter-name>
+    <filter-class>org.springframework.orm.hibernate5.support.OpenSessionInViewFilter</filter-class>
+  </filter>
+  <filter-mapping>
+    <filter-name>openSessionInView</filter-name>
+    <url-pattern>/*</url-pattern>
+  </filter-mapping>
+
     <error-page>
   		<exception-type>java.lang.RuntimeException</exception-type>
   		<location>/Error.jsp</location>
```

#### `src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java
index deb71d9..98f9346 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java
@@ -1,14 +1,5 @@
 package mx.com.cursodia.javaEE2022.Beans;
 
-import java.util.List;
-
-import org.hibernate.Session;
-import org.hibernate.Transaction;
-import org.hibernate.query.Query;
-
-import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
-import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
-
 /**
  * La OFERTA de un proveedor sobre un titulo del catalogo: a que precio lo
  * compra la tienda, a que precio lo vende, y cuanta cantidad tiene ese
@@ -18,6 +9,9 @@ import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
  * Al escalar a multiples proveedores, el titulo se separo en
  * {@link VideojuegoCatalogo} y esta clase paso a representar el renglon de
  * "quien lo vende y en que condiciones".
+ *
+ * La persistencia vive en VideojuegoRepositorio / VideojuegoServicio: esta
+ * clase es solo el estado que Hibernate mapea.
  */
 public class Videojuego
 {
@@ -57,158 +51,6 @@ public class Videojuego
 	public int getVj_cantidad() { return vj_cantidad; }
 	public void setVj_cantidad(int vj_cantidad) { this.vj_cantidad = vj_cantidad; }
 
-	@SuppressWarnings("unchecked")
-	public static List<Videojuego> buscarTodos() throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM Videojuego").list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al listar las ofertas de videojuegos", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static Videojuego buscarPorId(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.get(Videojuego.class, id);
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al buscar la oferta " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	@SuppressWarnings("unchecked")
-	public static List<Videojuego> filtrarPorProveedor(int cat_prov_id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv")
-					.setParameter("idProv", cat_prov_id)
-					.list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al filtrar por proveedor " + cat_prov_id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	/**
-	 * REGLA DE DECISION: dado un titulo del catalogo y una cantidad requerida,
-	 * regresa las ofertas de los proveedores que (a) tienen suficiente stock
-	 * y (b) estan autorizados para la plataforma de ese titulo segun
-	 * ProveedorPlataforma. Es el join de las 3 tablas nuevas del esquema.
-	 */
-	@SuppressWarnings("unchecked")
-	public static List<Videojuego> buscarProveedoresQuePuedenSurtir(int cat_vid_id, int cantidadRequerida) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			String hql = "FROM Videojuego v "
-					+ "WHERE v.videojuegoCatalogo.cat_vid_id = :catVidId "
-					+ "AND v.vj_cantidad >= :cantidad "
-					+ "AND EXISTS (FROM ProveedorPlataforma pp "
-					+ "            WHERE pp.proveedor = v.proveedor "
-					+ "            AND pp.plataforma = v.videojuegoCatalogo.plataforma) "
-					+ "ORDER BY v.vj_precio_compra ASC";
-			Query<Videojuego> query = session.createQuery(hql, Videojuego.class);
-			query.setParameter("catVidId", cat_vid_id);
-			query.setParameter("cantidad", cantidadRequerida);
-			return query.list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al calcular que proveedores pueden surtir el titulo " + cat_vid_id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void insertar(Videojuego oferta) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.persist(oferta);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al insertar la oferta de videojuego", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void actualizar(Videojuego oferta) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.merge(oferta);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al actualizar la oferta " + oferta.getVj_id(), e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static boolean borrar(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			Videojuego v = session.get(Videojuego.class, id);
-			if(v == null) { transaction.rollback(); return false; }
-			session.remove(v);
-			transaction.commit();
-			return true;
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al borrar la oferta " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
 	@Override
 	public String toString()
 	{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java
index 48de967..2e95969 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java
@@ -1,17 +1,11 @@
 package mx.com.cursodia.javaEE2022.Beans;
 
-import java.util.List;
-
-import org.hibernate.Session;
-import org.hibernate.Transaction;
-
-import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
-import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
-
 /**
  * Catalogo de proveedores. Mapea la tabla cat_proveedores.
  * (Antes mapeaba la tabla plana "proveedores" via JDBC; migrado a Hibernate
  * al escalar al esquema de 5 tablas.)
+ *
+ * La persistencia vive en ProveedorRepositorio / ProveedorServicio.
  */
 public class Proveedor
 {
@@ -46,104 +40,6 @@ public class Proveedor
 	public String getCat_prov_direccion() { return cat_prov_direccion; }
 	public void setCat_prov_direccion(String cat_prov_direccion) { this.cat_prov_direccion = cat_prov_direccion; }
 
-	@SuppressWarnings("unchecked")
-	public static List<Proveedor> buscarTodos() throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM Proveedor ORDER BY cat_prov_nombre").list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al listar proveedores", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static Proveedor buscarPorId(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.get(Proveedor.class, id);
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al buscar el proveedor " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void insertar(Proveedor proveedor) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.persist(proveedor);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al insertar el proveedor", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void actualizar(Proveedor proveedor) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.merge(proveedor);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al actualizar el proveedor " + proveedor.getCat_prov_id(), e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static boolean borrar(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			Proveedor p = session.get(Proveedor.class, id);
-			if(p == null) { transaction.rollback(); return false; }
-			session.remove(p);
-			transaction.commit();
-			return true;
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al borrar el proveedor " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
 	@Override
 	public String toString()
 	{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java
index 53854ac..2ad5f96 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java
@@ -1,17 +1,10 @@
 package mx.com.cursodia.javaEE2022.Beans;
 
-import java.util.List;
-
-import org.hibernate.Session;
-import org.hibernate.SessionFactory;
-import org.hibernate.Transaction;
-
-import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
-import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
-
 /**
  * Catalogo de plataformas (Nintendo Switch, PS5, Xbox, etc.)
  * Mapea la tabla cat_plataformas.
+ *
+ * La persistencia vive en PlataformaRepositorio / PlataformaServicio.
  */
 public class Plataforma
 {
@@ -36,104 +29,6 @@ public class Plataforma
 	public String getCat_pla_compania() { return cat_pla_compania; }
 	public void setCat_pla_compania(String cat_pla_compania) { this.cat_pla_compania = cat_pla_compania; }
 
-	@SuppressWarnings("unchecked")
-	public static List<Plataforma> buscarTodas() throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM Plataforma ORDER BY cat_pla_nombre").list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al listar plataformas", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static Plataforma buscarPorId(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.get(Plataforma.class, id);
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al buscar la plataforma " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void insertar(Plataforma plataforma) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.persist(plataforma);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al insertar la plataforma", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void actualizar(Plataforma plataforma) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.merge(plataforma);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al actualizar la plataforma " + plataforma.getCat_pla_id(), e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static boolean borrar(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			Plataforma p = session.get(Plataforma.class, id);
-			if(p == null) { transaction.rollback(); return false; }
-			session.remove(p);
-			transaction.commit();
-			return true;
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al borrar la plataforma " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
 	@Override
 	public String toString()
 	{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java
index 8928ead..6075d9f 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java
@@ -1,18 +1,12 @@
 package mx.com.cursodia.javaEE2022.Beans;
 
-import java.util.List;
-
-import org.hibernate.Session;
-import org.hibernate.Transaction;
-
-import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
-import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
-
 /**
  * Relacion N:M "que plataformas maneja cada proveedor".
  * Mapea la tabla proveedores_plataformas. Es la pieza clave de la regla de
  * decision: antes de asignarle una oferta a un proveedor, se valida que
  * exista un renglon aqui para su plataforma.
+ *
+ * La persistencia vive en ProveedorPlataformaRepositorio / AsignacionServicio.
  */
 public class ProveedorPlataforma
 {
@@ -37,67 +31,6 @@ public class ProveedorPlataforma
 	public Plataforma getPlataforma() { return plataforma; }
 	public void setPlataforma(Plataforma plataforma) { this.plataforma = plataforma; }
 
-	@SuppressWarnings("unchecked")
-	public static List<ProveedorPlataforma> buscarTodas() throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM ProveedorPlataforma").list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al listar asignaciones proveedor-plataforma", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void insertar(ProveedorPlataforma asignacion) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.persist(asignacion);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al insertar la asignacion proveedor-plataforma", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static boolean borrar(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			ProveedorPlataforma pp = session.get(ProveedorPlataforma.class, id);
-			if(pp == null) { transaction.rollback(); return false; }
-			session.remove(pp);
-			transaction.commit();
-			return true;
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al borrar la asignacion " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
 	@Override
 	public String toString()
 	{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java
index e3221ff..79d9525 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java
@@ -1,17 +1,11 @@
 package mx.com.cursodia.javaEE2022.Beans;
 
-import java.util.List;
-
-import org.hibernate.Session;
-import org.hibernate.Transaction;
-
-import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
-import mx.com.cursodia.javaEE2022.DataBaseH.HibernateHelper;
-
 /**
  * Catalogo de titulos (el "producto" en abstracto: nombre + plataforma).
  * Mapea la tabla cat_videojuegos. Distinto de {@link Videojuego}, que es la
  * OFERTA concreta de un proveedor sobre uno de estos titulos (precio, stock).
+ *
+ * La persistencia vive en VideojuegoCatalogoRepositorio / VideojuegoCatalogoServicio.
  */
 public class VideojuegoCatalogo
 {
@@ -41,104 +35,6 @@ public class VideojuegoCatalogo
 	public int getCat_vid_inventario() { return cat_vid_inventario; }
 	public void setCat_vid_inventario(int cat_vid_inventario) { this.cat_vid_inventario = cat_vid_inventario; }
 
-	@SuppressWarnings("unchecked")
-	public static List<VideojuegoCatalogo> buscarTodos() throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.createQuery("FROM VideojuegoCatalogo ORDER BY cat_vid_nombre").list();
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al listar el catalogo de videojuegos", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static VideojuegoCatalogo buscarPorId(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		try
-		{
-			return session.get(VideojuegoCatalogo.class, id);
-		}
-		catch(Exception e)
-		{
-			throw new DataBaseException("Error al buscar el titulo " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void insertar(VideojuegoCatalogo catalogo) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.persist(catalogo);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al insertar el titulo en el catalogo", e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static void actualizar(VideojuegoCatalogo catalogo) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			session.merge(catalogo);
-			transaction.commit();
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al actualizar el titulo " + catalogo.getCat_vid_id(), e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
-	public static boolean borrar(int id) throws DataBaseException
-	{
-		Session session = HibernateHelper.getSessionFactory().openSession();
-		Transaction transaction = session.beginTransaction();
-		try
-		{
-			VideojuegoCatalogo v = session.get(VideojuegoCatalogo.class, id);
-			if(v == null) { transaction.rollback(); return false; }
-			session.remove(v);
-			transaction.commit();
-			return true;
-		}
-		catch(Exception e)
-		{
-			transaction.rollback();
-			throw new DataBaseException("Error al borrar el titulo " + id, e);
-		}
-		finally
-		{
-			session.close();
-		}
-	}
-
 	@Override
 	public String toString()
 	{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java
index f10dde2..3eddc19 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java
@@ -1,46 +1,43 @@
 package mx.com.cursodia.javaEE2022.acciones;
 
-import java.lang.reflect.InvocationTargetException;
+import org.springframework.beans.BeansException;
+import org.springframework.context.ApplicationContext;
 
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
 /**
- * Contrato de todas las acciones del sistema (Command). Ademas trae el
- * mecanismo de resolucion por reflection que soporta el OCP: para agregar
- * una accion nueva basta con crear una clase "{Tipo}Accion" en el paquete
- * correspondiente, sin tocar ningun controlador ni esta clase.
+ * Contrato de todas las acciones del sistema (Command). La resolucion sigue
+ * siendo por nombre de clase para conservar el OCP: una accion nueva es una
+ * clase "{Tipo}Accion" en el paquete del dominio, anotada con @Component.
  *
- * A diferencia de la version original (un solo dominio), este resolver ya
- * NO asume un unico paquete de acciones: recibe el paquete destino como
- * parametro. Cada dominio (videojuegos, proveedores, plataformas,
- * asignaciones) expone su propia fachada de una linea sobre este metodo
- * (ver AccionVideojuegos, AccionProveedores, etc.) para no repetir el
- * try/catch de reflection en cada controlador (DRY).
+ * La instancia ya no se crea con reflection. Spring la construye e inyecta
+ * sus servicios; aqui solo se pide al contenedor. Cada dominio expone una
+ * fachada de una linea (AccionVideojuegos, AccionProveedores, etc.).
  */
 public abstract class Accion
 {
 	public abstract String ejecutar(HttpServletRequest request, HttpServletResponse response);
 
 	/**
-	 * Resuelve e instancia la Accion concreta para una URL tipo "/Tipo.ext"
-	 * dentro del paquete indicado.
+	 * Resuelve la Accion concreta para una URL tipo "/Tipo.ext" dentro del
+	 * paquete indicado, pidiendola al contexto de Spring.
 	 *
 	 * @param urlServlet   el path del servlet, p.ej. "/MostrarVideojuegos.do"
 	 * @param extension    la extension a recortar, p.ej. "do", "pro", "pla", "asig"
 	 * @param paqueteAcciones el paquete donde viven las clases "{Tipo}Accion" de ese dominio
+	 * @param contexto     el ApplicationContext de la aplicacion web
 	 */
-	protected static Accion resolver(String urlServlet, String extension, String paqueteAcciones) throws AccionException
+	protected static Accion resolver(String urlServlet, String extension, String paqueteAcciones, ApplicationContext contexto) throws AccionException
 	{
 		String tipo = urlServlet.substring(1, urlServlet.length() - (extension.length() + 1));
 		String fqcn = paqueteAcciones + "." + tipo + "Accion";
 		try
 		{
-			Class<?> c = Class.forName(fqcn);
-			return (Accion) c.getDeclaredConstructor().newInstance();
+			Class<?> clase = Class.forName(fqcn);
+			return (Accion) contexto.getBean(clase);
 		}
-		catch(ClassNotFoundException | InstantiationException | IllegalAccessException | IllegalArgumentException
-				| InvocationTargetException | NoSuchMethodException | SecurityException | ClassCastException e)
+		catch(ClassNotFoundException | BeansException | ClassCastException e)
 		{
 			throw new AccionException("No existe una accion registrada para: " + fqcn, e);
 		}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java
index d2103e3..80b3daf 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java
@@ -1,8 +1,8 @@
 package mx.com.cursodia.javaEE2022.acciones;
 
 /**
- * Se lanza cuando el mecanismo de reflection de {@link Accion} no logra
- * resolver o instanciar la clase de accion correspondiente a una URL.
+ * Se lanza cuando {@link Accion} no logra resolver en el contenedor de Spring
+ * la clase de accion correspondiente a una URL.
  */
 public class AccionException extends Exception
 {
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java
index 9ef3b2c..d7b7e4e 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java
@@ -1,20 +1,23 @@
 package mx.com.cursodia.javaEE2022.acciones.videojuegos;
 
+import org.springframework.context.ApplicationContext;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 
 /**
- * Punto de entrada de reflection para el dominio Videojuegos (la oferta
- * proveedor-titulo). Fija su propio paquete y extension de URL; el
- * ControladorVideojuegos solo conoce este metodo, nunca las clases concretas.
+ * Punto de entrada del dominio Videojuegos (la oferta proveedor-titulo).
+ * Fija su propio paquete y extension de URL; el ControladorVideojuegos solo
+ * conoce este metodo, nunca las clases concretas. La instancia sale del
+ * contenedor de Spring.
  */
 public abstract class AccionVideojuegos extends Accion
 {
 	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.videojuegos";
 	private static final String EXTENSION = "do";
 
-	public static Accion getAccion(String urlServlet) throws AccionException
+	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
 	{
-		return resolver(urlServlet, EXTENSION, PAQUETE);
+		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java
index 45b21da..11c2238 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java
@@ -1,18 +1,21 @@
 package mx.com.cursodia.javaEE2022.acciones.proveedores;
 
+import org.springframework.context.ApplicationContext;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 
 /**
- * Punto de entrada de reflection para el dominio Proveedores (cat_proveedores).
+ * Punto de entrada del dominio Proveedores (cat_proveedores). La instancia
+ * sale del contenedor de Spring.
  */
 public abstract class AccionProveedores extends Accion
 {
 	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.proveedores";
 	private static final String EXTENSION = "pro";
 
-	public static Accion getAccion(String urlServlet) throws AccionException
+	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
 	{
-		return resolver(urlServlet, EXTENSION, PAQUETE);
+		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java
index c59cb72..2868807 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java
@@ -1,18 +1,21 @@
 package mx.com.cursodia.javaEE2022.acciones.plataformas;
 
+import org.springframework.context.ApplicationContext;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 
 /**
- * Punto de entrada de reflection para el dominio Plataformas (cat_plataformas).
+ * Punto de entrada del dominio Plataformas (cat_plataformas). La instancia
+ * sale del contenedor de Spring.
  */
 public abstract class AccionPlataformas extends Accion
 {
 	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.plataformas";
 	private static final String EXTENSION = "pla";
 
-	public static Accion getAccion(String urlServlet) throws AccionException
+	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
 	{
-		return resolver(urlServlet, EXTENSION, PAQUETE);
+		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java
index b0373d2..88ae262 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java
@@ -1,19 +1,21 @@
 package mx.com.cursodia.javaEE2022.acciones.asignaciones;
 
+import org.springframework.context.ApplicationContext;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 
 /**
- * Punto de entrada de reflection para el dominio Asignaciones
- * (proveedores_plataformas: que plataformas maneja cada proveedor).
+ * Punto de entrada del dominio Asignaciones (proveedores_plataformas: que
+ * plataformas maneja cada proveedor). La instancia sale del contenedor de Spring.
  */
 public abstract class AccionAsignaciones extends Accion
 {
 	private static final String PAQUETE = "mx.com.cursodia.javaEE2022.acciones.asignaciones";
 	private static final String EXTENSION = "asig";
 
-	public static Accion getAccion(String urlServlet) throws AccionException
+	public static Accion getAccion(String urlServlet, ApplicationContext contexto) throws AccionException
 	{
-		return resolver(urlServlet, EXTENSION, PAQUETE);
+		return resolver(urlServlet, EXTENSION, PAQUETE, contexto);
 	}
 }
```

#### `src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java
index d6d8973..c8e9992 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java
@@ -8,6 +8,9 @@ import javax.servlet.http.HttpServlet;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.web.context.WebApplicationContext;
+import org.springframework.web.context.support.WebApplicationContextUtils;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 import mx.com.cursodia.javaEE2022.acciones.videojuegos.AccionVideojuegos;
@@ -16,6 +19,7 @@ import mx.com.cursodia.javaEE2022.acciones.videojuegos.AccionVideojuegos;
  * Front Controller del dominio Videojuegos (mapeado a *.do). Solo conoce
  * AccionVideojuegos.getAccion(...): nunca importa una clase concreta de
  * acciones.videojuegos, por eso agregar una accion nueva (OCP) no lo toca.
+ * La accion la resuelve el contenedor de Spring, con sus servicios ya inyectados.
  */
 public class ControladorVideojuegos extends HttpServlet
 {
@@ -37,7 +41,8 @@ public class ControladorVideojuegos extends HttpServlet
 	{
 		try
 		{
-			Accion accion = AccionVideojuegos.getAccion(request.getServletPath());
+			WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
+			Accion accion = AccionVideojuegos.getAccion(request.getServletPath(), contexto);
 			RequestDispatcher despachador = request.getRequestDispatcher(accion.ejecutar(request, response));
 			despachador.forward(request, response);
 		}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java
index 4b6d83b..3e9ea27 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java
@@ -8,6 +8,9 @@ import javax.servlet.http.HttpServlet;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.web.context.WebApplicationContext;
+import org.springframework.web.context.support.WebApplicationContextUtils;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 import mx.com.cursodia.javaEE2022.acciones.proveedores.AccionProveedores;
@@ -35,7 +38,8 @@ public class ControladorProveedores extends HttpServlet
 	{
 		try
 		{
-			Accion accion = AccionProveedores.getAccion(request.getServletPath());
+			WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
+			Accion accion = AccionProveedores.getAccion(request.getServletPath(), contexto);
 			RequestDispatcher despachador = request.getRequestDispatcher(accion.ejecutar(request, response));
 			despachador.forward(request, response);
 		}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java
index 40c4f41..02e58b5 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java
@@ -8,6 +8,9 @@ import javax.servlet.http.HttpServlet;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.web.context.WebApplicationContext;
+import org.springframework.web.context.support.WebApplicationContextUtils;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 import mx.com.cursodia.javaEE2022.acciones.plataformas.AccionPlataformas;
@@ -35,7 +38,8 @@ public class ControladorPlataformas extends HttpServlet
 	{
 		try
 		{
-			Accion accion = AccionPlataformas.getAccion(request.getServletPath());
+			WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
+			Accion accion = AccionPlataformas.getAccion(request.getServletPath(), contexto);
 			RequestDispatcher despachador = request.getRequestDispatcher(accion.ejecutar(request, response));
 			despachador.forward(request, response);
 		}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java
index 2167f86..f1a960c 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java
@@ -8,6 +8,9 @@ import javax.servlet.http.HttpServlet;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.web.context.WebApplicationContext;
+import org.springframework.web.context.support.WebApplicationContextUtils;
+
 import mx.com.cursodia.javaEE2022.acciones.Accion;
 import mx.com.cursodia.javaEE2022.acciones.AccionException;
 import mx.com.cursodia.javaEE2022.acciones.asignaciones.AccionAsignaciones;
@@ -35,7 +38,8 @@ public class ControladorAsignaciones extends HttpServlet
 	{
 		try
 		{
-			Accion accion = AccionAsignaciones.getAccion(request.getServletPath());
+			WebApplicationContext contexto = WebApplicationContextUtils.getRequiredWebApplicationContext(getServletContext());
+			Accion accion = AccionAsignaciones.getAccion(request.getServletPath(), contexto);
 			RequestDispatcher despachador = request.getRequestDispatcher(accion.ejecutar(request, response));
 			despachador.forward(request, response);
 		}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java
index 7c4fdba..f4f53ff 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java
@@ -5,12 +5,26 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
+@Component
 public class MostrarVideojuegosAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public MostrarVideojuegosAccion(VideojuegoServicio videojuegoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -18,8 +32,8 @@ public class MostrarVideojuegosAccion extends AccionVideojuegos
 		List<Proveedor> listaDeProveedores = null;
 		try
 		{
-			listaDeOfertas = Videojuego.buscarTodos();
-			listaDeProveedores = Proveedor.buscarTodos();
+			listaDeOfertas = videojuegoServicio.buscarTodos();
+			listaDeProveedores = proveedorServicio.buscarTodos();
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java
index 5ef9c4a..702f1e6 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java
@@ -3,24 +3,41 @@ package mx.com.cursodia.javaEE2022.acciones.videojuegos;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
 import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
+@Component
 public class InsertarVideojuegoAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final VideojuegoCatalogoServicio catalogoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public InsertarVideojuegoAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.catalogoServicio = catalogoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
-			VideojuegoCatalogo catalogo = VideojuegoCatalogo.buscarPorId(Integer.parseInt(request.getParameter("CATVID")));
-			Proveedor proveedor = Proveedor.buscarPorId(Integer.parseInt(request.getParameter("CATPROV")));
+			VideojuegoCatalogo catalogo = catalogoServicio.buscarPorId(Integer.parseInt(request.getParameter("CATVID")));
+			Proveedor proveedor = proveedorServicio.buscarPorId(Integer.parseInt(request.getParameter("CATPROV")));
 			float precioCompra = Float.parseFloat(request.getParameter("PCOMPRA"));
 			float precioVenta = Float.parseFloat(request.getParameter("PVENTA"));
 			int cantidad = Integer.parseInt(request.getParameter("CANT"));
-			Videojuego.insertar(new Videojuego(catalogo, proveedor, precioCompra, precioVenta, cantidad));
+			videojuegoServicio.insertar(new Videojuego(catalogo, proveedor, precioCompra, precioVenta, cantidad));
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java
index bc0da46..bb68435 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java
@@ -3,27 +3,44 @@ package mx.com.cursodia.javaEE2022.acciones.videojuegos;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
 import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
+@Component
 public class ModificarVideojuegoAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final VideojuegoCatalogoServicio catalogoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public ModificarVideojuegoAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.catalogoServicio = catalogoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("VJ"));
-			VideojuegoCatalogo catalogo = VideojuegoCatalogo.buscarPorId(Integer.parseInt(request.getParameter("CATVID")));
-			Proveedor proveedor = Proveedor.buscarPorId(Integer.parseInt(request.getParameter("CATPROV")));
+			VideojuegoCatalogo catalogo = catalogoServicio.buscarPorId(Integer.parseInt(request.getParameter("CATVID")));
+			Proveedor proveedor = proveedorServicio.buscarPorId(Integer.parseInt(request.getParameter("CATPROV")));
 			float precioCompra = Float.parseFloat(request.getParameter("PCOMPRA"));
 			float precioVenta = Float.parseFloat(request.getParameter("PVENTA"));
 			int cantidad = Integer.parseInt(request.getParameter("CANT"));
 			Videojuego oferta = new Videojuego(catalogo, proveedor, precioCompra, precioVenta, cantidad);
 			oferta.setVj_id(id);
-			Videojuego.actualizar(oferta);
+			videojuegoServicio.actualizar(oferta);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java
index ed17307..2c5fe59 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.videojuegos;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Videojuego;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
+@Component
 public class BorrarVideojuegoAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+
+	public BorrarVideojuegoAccion(VideojuegoServicio videojuegoServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("VJ"));
-			Videojuego.borrar(id);
+			videojuegoServicio.borrar(id);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java
index e82d206..4440fbf 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java
@@ -5,23 +5,36 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
-import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
 /**
  * LA REGLA DE DECISION: dado un titulo del catalogo y una cantidad
  * requerida, muestra que proveedores pueden surtirla (tienen stock
  * suficiente Y estan autorizados para esa plataforma).
  */
+@Component
 public class BuscarProveedoresParaSurtirAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final VideojuegoCatalogoServicio catalogoServicio;
+
+	public BuscarProveedoresParaSurtirAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.catalogoServicio = catalogoServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
-			request.setAttribute("listaDeCatalogo", VideojuegoCatalogo.buscarTodos());
+			request.setAttribute("listaDeCatalogo", catalogoServicio.buscarTodos());
 
 			String catVidParam = request.getParameter("CATVID");
 			String cantParam = request.getParameter("CANT");
@@ -29,7 +42,7 @@ public class BuscarProveedoresParaSurtirAccion extends AccionVideojuegos
 			{
 				int catVidId = Integer.parseInt(catVidParam);
 				int cantidad = Integer.parseInt(cantParam);
-				List<Videojuego> proveedoresQuePuedenSurtir = Videojuego.buscarProveedoresQuePuedenSurtir(catVidId, cantidad);
+				List<Videojuego> proveedoresQuePuedenSurtir = videojuegoServicio.buscarProveedoresQuePuedenSurtir(catVidId, cantidad);
 				request.setAttribute("proveedoresQuePuedenSurtir", proveedoresQuePuedenSurtir);
 				request.setAttribute("catVidIdConsultado", catVidId);
 				request.setAttribute("cantidadConsultada", cantidad);
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java
index b85cae9..2b65ff8 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java
@@ -5,18 +5,32 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
 /**
  * Reemplaza el "if" hardcodeado que antes vivia en el Controlador
  * (comparaba el parametro Proveedor contra "Seleccionar" ahi mismo). Esa
  * decision es logica de negocio de ESTE dominio, asi que ahora vive aqui:
- * el controlador vuelve a ser agnostico, solo enruta por reflection.
+ * el controlador vuelve a ser agnostico, solo enruta.
  */
+@Component
 public class FiltrarVideojuegosPorProveedorAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public FiltrarVideojuegosPorProveedorAccion(VideojuegoServicio videojuegoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -27,13 +41,13 @@ public class FiltrarVideojuegosPorProveedorAccion extends AccionVideojuegos
 		{
 			if(proveedorParam == null || proveedorParam.equals("Seleccionar"))
 			{
-				listaDeOfertas = Videojuego.buscarTodos();
+				listaDeOfertas = videojuegoServicio.buscarTodos();
 			}
 			else
 			{
-				listaDeOfertas = Videojuego.filtrarPorProveedor(Integer.parseInt(proveedorParam));
+				listaDeOfertas = videojuegoServicio.filtrarPorProveedor(Integer.parseInt(proveedorParam));
 			}
-			listaDeProveedores = Proveedor.buscarTodos();
+			listaDeProveedores = proveedorServicio.buscarTodos();
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java
index fd740c4..12e970f 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java
@@ -1,26 +1,38 @@
 package mx.com.cursodia.javaEE2022.acciones.videojuegos;
 
-import java.util.List;
-
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Proveedor;
-import mx.com.cursodia.javaEE2022.Beans.Videojuego;
-import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
+@Component
 public class FormularioEditarVideojuegoAccion extends AccionVideojuegos
 {
+	private final VideojuegoServicio videojuegoServicio;
+	private final VideojuegoCatalogoServicio catalogoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public FormularioEditarVideojuegoAccion(VideojuegoServicio videojuegoServicio, VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.videojuegoServicio = videojuegoServicio;
+		this.catalogoServicio = catalogoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("VJ"));
-			request.setAttribute("oferta", Videojuego.buscarPorId(id));
-			request.setAttribute("listaDeCatalogo", VideojuegoCatalogo.buscarTodos());
-			request.setAttribute("listaDeProveedores", Proveedor.buscarTodos());
+			request.setAttribute("oferta", videojuegoServicio.buscarPorId(id));
+			request.setAttribute("listaDeCatalogo", catalogoServicio.buscarTodos());
+			request.setAttribute("listaDeProveedores", proveedorServicio.buscarTodos());
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java
index 8887bcd..3b9e6ab 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java
@@ -5,12 +5,26 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoCatalogoServicio;
 
+@Component
 public class FormularioInsertarVideojuegoAccion extends AccionVideojuegos
 {
+	private final VideojuegoCatalogoServicio catalogoServicio;
+	private final ProveedorServicio proveedorServicio;
+
+	public FormularioInsertarVideojuegoAccion(VideojuegoCatalogoServicio catalogoServicio, ProveedorServicio proveedorServicio)
+	{
+		this.catalogoServicio = catalogoServicio;
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -18,8 +32,8 @@ public class FormularioInsertarVideojuegoAccion extends AccionVideojuegos
 		List<Proveedor> listaDeProveedores = null;
 		try
 		{
-			listaDeCatalogo = VideojuegoCatalogo.buscarTodos();
-			listaDeProveedores = Proveedor.buscarTodos();
+			listaDeCatalogo = catalogoServicio.buscarTodos();
+			listaDeProveedores = proveedorServicio.buscarTodos();
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java
index 51a67b2..472c671 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java
@@ -5,18 +5,29 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class MostrarProveedoresAccion extends AccionProveedores
 {
+	private final ProveedorServicio proveedorServicio;
+
+	public MostrarProveedoresAccion(ProveedorServicio proveedorServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		List<Proveedor> listaDeProveedores = null;
 		try
 		{
-			listaDeProveedores = Proveedor.buscarTodos();
+			listaDeProveedores = proveedorServicio.buscarTodos();
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java
index dabaa89..ab661da 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java
@@ -3,11 +3,22 @@ package mx.com.cursodia.javaEE2022.acciones.proveedores;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class InsertarProveedorAccion extends AccionProveedores
 {
+	private final ProveedorServicio proveedorServicio;
+
+	public InsertarProveedorAccion(ProveedorServicio proveedorServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -17,7 +28,7 @@ public class InsertarProveedorAccion extends AccionProveedores
 			String tel = request.getParameter("TEL");
 			String correo = request.getParameter("MAIL");
 			String direccion = request.getParameter("DIR");
-			Proveedor.insertar(new Proveedor(nombre, tel, correo, direccion));
+			proveedorServicio.insertar(new Proveedor(nombre, tel, correo, direccion));
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java
index 0626b38..2a71cba 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java
@@ -3,11 +3,22 @@ package mx.com.cursodia.javaEE2022.acciones.proveedores;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class ModificarProveedorAccion extends AccionProveedores
 {
+	private final ProveedorServicio proveedorServicio;
+
+	public ModificarProveedorAccion(ProveedorServicio proveedorServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -17,7 +28,7 @@ public class ModificarProveedorAccion extends AccionProveedores
 			Proveedor proveedor = new Proveedor(request.getParameter("NOM"), request.getParameter("TEL"),
 					request.getParameter("MAIL"), request.getParameter("DIR"));
 			proveedor.setCat_prov_id(id);
-			Proveedor.actualizar(proveedor);
+			proveedorServicio.actualizar(proveedor);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java
index 9e75405..064e651 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.proveedores;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Proveedor;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class BorrarProveedorAccion extends AccionProveedores
 {
+	private final ProveedorServicio proveedorServicio;
+
+	public BorrarProveedorAccion(ProveedorServicio proveedorServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("PROV"));
-			Proveedor.borrar(id);
+			proveedorServicio.borrar(id);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java
index 9a15b57..6daf375 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.proveedores;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Proveedor;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class FormularioEditarProveedorAccion extends AccionProveedores
 {
+	private final ProveedorServicio proveedorServicio;
+
+	public FormularioEditarProveedorAccion(ProveedorServicio proveedorServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("PROV"));
-			request.setAttribute("proveedor", Proveedor.buscarPorId(id));
+			request.setAttribute("proveedor", proveedorServicio.buscarPorId(id));
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java
index b4eacad..682d36c 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java
@@ -3,6 +3,9 @@ package mx.com.cursodia.javaEE2022.acciones.proveedores;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
+@Component
 public class FormularioInsertarProveedorAccion extends AccionProveedores
 {
 	@Override
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java
index 210ad59..64bb25d 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java
@@ -5,18 +5,29 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
 
+@Component
 public class MostrarPlataformasAccion extends AccionPlataformas
 {
+	private final PlataformaServicio plataformaServicio;
+
+	public MostrarPlataformasAccion(PlataformaServicio plataformaServicio)
+	{
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		List<Plataforma> listaDePlataformas = null;
 		try
 		{
-			listaDePlataformas = Plataforma.buscarTodas();
+			listaDePlataformas = plataformaServicio.buscarTodas();
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java
index 933b650..a590ae8 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java
@@ -3,17 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.plataformas;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
 
+@Component
 public class InsertarPlataformaAccion extends AccionPlataformas
 {
+	private final PlataformaServicio plataformaServicio;
+
+	public InsertarPlataformaAccion(PlataformaServicio plataformaServicio)
+	{
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
-			Plataforma.insertar(new Plataforma(request.getParameter("NOM"), request.getParameter("COMP")));
+			plataformaServicio.insertar(new Plataforma(request.getParameter("NOM"), request.getParameter("COMP")));
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java
index fd55af0..f5e6b0c 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java
@@ -3,11 +3,22 @@ package mx.com.cursodia.javaEE2022.acciones.plataformas;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
 
+@Component
 public class ModificarPlataformaAccion extends AccionPlataformas
 {
+	private final PlataformaServicio plataformaServicio;
+
+	public ModificarPlataformaAccion(PlataformaServicio plataformaServicio)
+	{
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
@@ -16,7 +27,7 @@ public class ModificarPlataformaAccion extends AccionPlataformas
 			int id = Integer.parseInt(request.getParameter("PLA"));
 			Plataforma plataforma = new Plataforma(request.getParameter("NOM"), request.getParameter("COMP"));
 			plataforma.setCat_pla_id(id);
-			Plataforma.actualizar(plataforma);
+			plataformaServicio.actualizar(plataforma);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java
index 3e7ae72..a9cb114 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.plataformas;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Plataforma;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
 
+@Component
 public class BorrarPlataformaAccion extends AccionPlataformas
 {
+	private final PlataformaServicio plataformaServicio;
+
+	public BorrarPlataformaAccion(PlataformaServicio plataformaServicio)
+	{
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("PLA"));
-			Plataforma.borrar(id);
+			plataformaServicio.borrar(id);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java
index 60c46fd..f3e3568 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.plataformas;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Plataforma;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
 
+@Component
 public class FormularioEditarPlataformaAccion extends AccionPlataformas
 {
+	private final PlataformaServicio plataformaServicio;
+
+	public FormularioEditarPlataformaAccion(PlataformaServicio plataformaServicio)
+	{
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("PLA"));
-			request.setAttribute("plataforma", Plataforma.buscarPorId(id));
+			request.setAttribute("plataforma", plataformaServicio.buscarPorId(id));
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java
index 94f3cc8..5a0122e 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java
@@ -3,6 +3,9 @@ package mx.com.cursodia.javaEE2022.acciones.plataformas;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
+@Component
 public class FormularioInsertarPlataformaAccion extends AccionPlataformas
 {
 	@Override
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java
index 2436212..d616c90 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java
@@ -5,18 +5,29 @@ import java.util.List;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;
 
+@Component
 public class MostrarAsignacionesAccion extends AccionAsignaciones
 {
+	private final AsignacionServicio asignacionServicio;
+
+	public MostrarAsignacionesAccion(AsignacionServicio asignacionServicio)
+	{
+		this.asignacionServicio = asignacionServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		List<ProveedorPlataforma> listaDeAsignaciones = null;
 		try
 		{
-			listaDeAsignaciones = ProveedorPlataforma.buscarTodas();
+			listaDeAsignaciones = asignacionServicio.buscarTodas();
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java
index fdb4030..0f28aa7 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java
@@ -3,21 +3,38 @@ package mx.com.cursodia.javaEE2022.acciones.asignaciones;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.Beans.Plataforma;
 import mx.com.cursodia.javaEE2022.Beans.Proveedor;
 import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class InsertarAsignacionAccion extends AccionAsignaciones
 {
+	private final AsignacionServicio asignacionServicio;
+	private final ProveedorServicio proveedorServicio;
+	private final PlataformaServicio plataformaServicio;
+
+	public InsertarAsignacionAccion(AsignacionServicio asignacionServicio, ProveedorServicio proveedorServicio, PlataformaServicio plataformaServicio)
+	{
+		this.asignacionServicio = asignacionServicio;
+		this.proveedorServicio = proveedorServicio;
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
-			Proveedor proveedor = Proveedor.buscarPorId(Integer.parseInt(request.getParameter("PROV")));
-			Plataforma plataforma = Plataforma.buscarPorId(Integer.parseInt(request.getParameter("PLA")));
-			ProveedorPlataforma.insertar(new ProveedorPlataforma(proveedor, plataforma));
+			Proveedor proveedor = proveedorServicio.buscarPorId(Integer.parseInt(request.getParameter("PROV")));
+			Plataforma plataforma = plataformaServicio.buscarPorId(Integer.parseInt(request.getParameter("PLA")));
+			asignacionServicio.insertar(new ProveedorPlataforma(proveedor, plataforma));
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java
index 51c5f81..3d6aea2 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java
@@ -3,18 +3,28 @@ package mx.com.cursodia.javaEE2022.acciones.asignaciones;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.AsignacionServicio;
 
+@Component
 public class BorrarAsignacionAccion extends AccionAsignaciones
 {
+	private final AsignacionServicio asignacionServicio;
+
+	public BorrarAsignacionAccion(AsignacionServicio asignacionServicio)
+	{
+		this.asignacionServicio = asignacionServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
 			int id = Integer.parseInt(request.getParameter("PP"));
-			ProveedorPlataforma.borrar(id);
+			asignacionServicio.borrar(id);
 		}
 		catch(DataBaseException | NumberFormatException e)
 		{
```

#### `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java
index 046808d..fa888e1 100644
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java
+++ b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java
@@ -3,19 +3,31 @@ package mx.com.cursodia.javaEE2022.acciones.asignaciones;
 import javax.servlet.http.HttpServletRequest;
 import javax.servlet.http.HttpServletResponse;
 
-import mx.com.cursodia.javaEE2022.Beans.Plataforma;
-import mx.com.cursodia.javaEE2022.Beans.Proveedor;
+import org.springframework.stereotype.Component;
+
 import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
+import mx.com.cursodia.javaEE2022.servicio.PlataformaServicio;
+import mx.com.cursodia.javaEE2022.servicio.ProveedorServicio;
 
+@Component
 public class FormularioInsertarAsignacionAccion extends AccionAsignaciones
 {
+	private final ProveedorServicio proveedorServicio;
+	private final PlataformaServicio plataformaServicio;
+
+	public FormularioInsertarAsignacionAccion(ProveedorServicio proveedorServicio, PlataformaServicio plataformaServicio)
+	{
+		this.proveedorServicio = proveedorServicio;
+		this.plataformaServicio = plataformaServicio;
+	}
+
 	@Override
 	public String ejecutar(HttpServletRequest request, HttpServletResponse response)
 	{
 		try
 		{
-			request.setAttribute("listaDeProveedores", Proveedor.buscarTodos());
-			request.setAttribute("listaDePlataformas", Plataforma.buscarTodas());
+			request.setAttribute("listaDeProveedores", proveedorServicio.buscarTodos());
+			request.setAttribute("listaDePlataformas", plataformaServicio.buscarTodas());
 		}
 		catch(DataBaseException e)
 		{
```

#### `src/main/java/pruebas/HibernatePruebas.java`

```diff
diff --git a/TiendaVideojuegos/src/main/java/pruebas/HibernatePruebas.java b/TiendaVideojuegos/src/main/java/pruebas/HibernatePruebas.java
index b1177a1..59f7831 100644
--- a/TiendaVideojuegos/src/main/java/pruebas/HibernatePruebas.java
+++ b/TiendaVideojuegos/src/main/java/pruebas/HibernatePruebas.java
@@ -2,67 +2,76 @@ package pruebas;
 
 import java.util.List;
 
-import org.hibernate.HibernateException;
-import org.hibernate.Session;
-import org.hibernate.SessionFactory;
-import org.hibernate.Transaction;
-import org.hibernate.cfg.Configuration;
+import org.springframework.context.annotation.AnnotationConfigApplicationContext;
+import org.springframework.transaction.PlatformTransactionManager;
+import org.springframework.transaction.support.TransactionTemplate;
 
 import mx.com.cursodia.javaEE2022.Beans.Videojuego;
+import mx.com.cursodia.javaEE2022.config.AppConfig;
+import mx.com.cursodia.javaEE2022.servicio.VideojuegoServicio;
 
 /**
  * Clase de pruebas manuales (no JUnit) contra el esquema de 5 tablas.
- * Sirve para validar el mapeo Hibernate desde consola, sin pasar por
- * servlets/JSP.
+ * Arranca el mismo contexto de Spring que la aplicacion web, para validar
+ * el mapeo y la regla de decision desde consola, sin pasar por servlets/JSP.
+ *
+ * La impresion va dentro de una transaccion porque toString() navega
+ * asociaciones lazy (titulo, proveedor, plataforma) y la sesion tiene que
+ * seguir abierta. En la web eso lo hace OpenSessionInViewFilter.
  */
 public class HibernatePruebas
 {
-	Session session = null;
-	Transaction transaction = null;
+	private VideojuegoServicio videojuegoServicio;
+	private TransactionTemplate transaccion;
 
 	public static void main(String[] args)
 	{
-		HibernatePruebas hp = new HibernatePruebas();
-		hp.mostrarOfertas();
-		hp.probarReglaDeDecision();
+		try(AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(AppConfig.class))
+		{
+			HibernatePruebas hp = new HibernatePruebas();
+			hp.videojuegoServicio = contexto.getBean(VideojuegoServicio.class);
+			hp.transaccion = new TransactionTemplate(contexto.getBean(PlatformTransactionManager.class));
+			hp.mostrarOfertas();
+			hp.probarReglaDeDecision();
+		}
 	}
 
 	private void mostrarOfertas()
 	{
-		try
+		transaccion.executeWithoutResult(status ->
 		{
-			SessionFactory factoria = new Configuration().configure().buildSessionFactory();
-			session = factoria.openSession();
-			List<Videojuego> lista = session.createQuery("from Videojuego", Videojuego.class).list();
-			for(Videojuego v : lista)
+			try
 			{
-				System.out.println(v);
+				List<Videojuego> lista = videojuegoServicio.buscarTodos();
+				for(Videojuego v : lista)
+				{
+					System.out.println(v);
+				}
 			}
-		}
-		catch(HibernateException e)
-		{
-			System.out.println(e.getMessage());
-		}
-		finally
-		{
-			if(session != null) session.close();
-		}
+			catch(Exception e)
+			{
+				System.out.println(e.getMessage());
+			}
+		});
 	}
 
 	/** Ejemplo: que proveedores pueden surtir 10 unidades del titulo con cat_vid_id = 1 */
 	private void probarReglaDeDecision()
 	{
-		try
+		transaccion.executeWithoutResult(status ->
 		{
-			List<Videojuego> proveedores = Videojuego.buscarProveedoresQuePuedenSurtir(1, 10);
-			for(Videojuego v : proveedores)
+			try
 			{
-				System.out.println(v);
+				List<Videojuego> proveedores = videojuegoServicio.buscarProveedoresQuePuedenSurtir(1, 10);
+				for(Videojuego v : proveedores)
+				{
+					System.out.println(v);
+				}
 			}
-		}
-		catch(Exception e)
-		{
-			System.out.println(e.getMessage());
-		}
+			catch(Exception e)
+			{
+				System.out.println(e.getMessage());
+			}
+		});
 	}
 }
```

### Archivos eliminados

#### `src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java` — baja

```diff
diff --git a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java b/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java
deleted file mode 100644
index 8abd4ce..0000000
--- a/TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java
+++ /dev/null
@@ -1,26 +0,0 @@
-package mx.com.cursodia.javaEE2022.DataBaseH;
-
-import org.hibernate.SessionFactory;
-import org.hibernate.cfg.Configuration;
-
-public class HibernateHelper 
-{
-	private static final SessionFactory sessionFactory = buildSessionFactory();
-	
-	private static SessionFactory buildSessionFactory()
-	{
-		try 
-		{
-			return new Configuration().configure().buildSessionFactory();
-		}
-		catch(Throwable ex)
-		{
-			System.err.println("Error al crear el factory de sesion "+ex);
-			throw new ExceptionInInitializerError(ex);
-		}
-	}
-	public static SessionFactory getSessionFactory()
-	{
-		return sessionFactory;
-	}
-}
```

### Archivos nuevos

#### `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java` — alta

```java
package mx.com.cursodia.javaEE2022.config;

import javax.sql.DataSource;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Raiz del contenedor de Spring. Sustituye al singleton estatico de
 * HibernateHelper: el DataSource, el SessionFactory y las transacciones nacen
 * aqui y se inyectan en repositorios y servicios.
 *
 * HibernateTransactionManager exige un javax.sql.DataSource. Las propiedades
 * connection.* de hibernate.cfg.xml usan DriverManagerConnectionProvider, que
 * no se puede unwrap a DataSource; por eso la conexion vive aqui.
 */
@Configuration
@ComponentScan(basePackages = {
		"mx.com.cursodia.javaEE2022.acciones",
		"mx.com.cursodia.javaEE2022.repositorio",
		"mx.com.cursodia.javaEE2022.servicio"
})
@EnableTransactionManagement
public class AppConfig
{
	@Bean
	public DataSource dataSource()
	{
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
		dataSource.setUrl("jdbc:mysql://localhost/gamers?serverTimezone=UTC");
		dataSource.setUsername("root");
		dataSource.setPassword("");
		return dataSource;
	}

	@Bean
	public LocalSessionFactoryBean sessionFactory(DataSource dataSource)
	{
		LocalSessionFactoryBean factory = new LocalSessionFactoryBean();
		factory.setDataSource(dataSource);
		factory.setConfigLocation(new ClassPathResource("hibernate.cfg.xml"));
		return factory;
	}

	@Bean
	public HibernateTransactionManager transactionManager(SessionFactory sessionFactory, DataSource dataSource)
	{
		HibernateTransactionManager tx = new HibernateTransactionManager();
		tx.setSessionFactory(sessionFactory);
		tx.setDataSource(dataSource);
		return tx;
	}

	@Bean
	public PersistenceExceptionTranslationPostProcessor exceptionTranslation()
	{
		return new PersistenceExceptionTranslationPostProcessor();
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java` — alta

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

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java` — alta

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;

@Repository
public class VideojuegoRepositorio extends RepositorioHibernate
{
	public VideojuegoRepositorio(SessionFactory sessionFactory)
	{
		super(sessionFactory);
	}

	public List<Videojuego> buscarTodos()
	{
		return session().createQuery("FROM Videojuego", Videojuego.class).list();
	}

	public Videojuego buscarPorId(int id)
	{
		return session().get(Videojuego.class, id);
	}

	public List<Videojuego> filtrarPorProveedor(int cat_prov_id)
	{
		return session().createQuery("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", Videojuego.class)
				.setParameter("idProv", cat_prov_id)
				.list();
	}

	/**
	 * REGLA DE DECISION: ofertas con stock suficiente cuyo proveedor esta
	 * autorizado para la plataforma del titulo.
	 */
	public List<Videojuego> buscarProveedoresQuePuedenSurtir(int cat_vid_id, int cantidadRequerida)
	{
		String hql = "FROM Videojuego v "
				+ "WHERE v.videojuegoCatalogo.cat_vid_id = :catVidId "
				+ "AND v.vj_cantidad >= :cantidad "
				+ "AND EXISTS (FROM ProveedorPlataforma pp "
				+ "            WHERE pp.proveedor = v.proveedor "
				+ "            AND pp.plataforma = v.videojuegoCatalogo.plataforma) "
				+ "ORDER BY v.vj_precio_compra ASC";
		return session().createQuery(hql, Videojuego.class)
				.setParameter("catVidId", cat_vid_id)
				.setParameter("cantidad", cantidadRequerida)
				.list();
	}

	public void insertar(Videojuego oferta)
	{
		session().persist(oferta);
	}

	public void actualizar(Videojuego oferta)
	{
		session().merge(oferta);
	}

	public boolean borrar(int id)
	{
		Videojuego v = session().get(Videojuego.class, id);
		if(v == null)
		{
			return false;
		}
		session().remove(v);
		return true;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java` — alta

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;

@Repository
public class ProveedorRepositorio extends RepositorioHibernate
{
	public ProveedorRepositorio(SessionFactory sessionFactory)
	{
		super(sessionFactory);
	}

	public List<Proveedor> buscarTodos()
	{
		return session().createQuery("FROM Proveedor ORDER BY cat_prov_nombre", Proveedor.class).list();
	}

	public Proveedor buscarPorId(int id)
	{
		return session().get(Proveedor.class, id);
	}

	public void insertar(Proveedor proveedor)
	{
		session().persist(proveedor);
	}

	public void actualizar(Proveedor proveedor)
	{
		session().merge(proveedor);
	}

	public boolean borrar(int id)
	{
		Proveedor p = session().get(Proveedor.class, id);
		if(p == null)
		{
			return false;
		}
		session().remove(p);
		return true;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java` — alta

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;

@Repository
public class PlataformaRepositorio extends RepositorioHibernate
{
	public PlataformaRepositorio(SessionFactory sessionFactory)
	{
		super(sessionFactory);
	}

	public List<Plataforma> buscarTodas()
	{
		return session().createQuery("FROM Plataforma ORDER BY cat_pla_nombre", Plataforma.class).list();
	}

	public Plataforma buscarPorId(int id)
	{
		return session().get(Plataforma.class, id);
	}

	public void insertar(Plataforma plataforma)
	{
		session().persist(plataforma);
	}

	public void actualizar(Plataforma plataforma)
	{
		session().merge(plataforma);
	}

	public boolean borrar(int id)
	{
		Plataforma p = session().get(Plataforma.class, id);
		if(p == null)
		{
			return false;
		}
		session().remove(p);
		return true;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java` — alta

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;

@Repository
public class VideojuegoCatalogoRepositorio extends RepositorioHibernate
{
	public VideojuegoCatalogoRepositorio(SessionFactory sessionFactory)
	{
		super(sessionFactory);
	}

	public List<VideojuegoCatalogo> buscarTodos()
	{
		return session().createQuery("FROM VideojuegoCatalogo ORDER BY cat_vid_nombre", VideojuegoCatalogo.class).list();
	}

	public VideojuegoCatalogo buscarPorId(int id)
	{
		return session().get(VideojuegoCatalogo.class, id);
	}

	public void insertar(VideojuegoCatalogo catalogo)
	{
		session().persist(catalogo);
	}

	public void actualizar(VideojuegoCatalogo catalogo)
	{
		session().merge(catalogo);
	}

	public boolean borrar(int id)
	{
		VideojuegoCatalogo v = session().get(VideojuegoCatalogo.class, id);
		if(v == null)
		{
			return false;
		}
		session().remove(v);
		return true;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java` — alta

```java
package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;

@Repository
public class ProveedorPlataformaRepositorio extends RepositorioHibernate
{
	public ProveedorPlataformaRepositorio(SessionFactory sessionFactory)
	{
		super(sessionFactory);
	}

	public List<ProveedorPlataforma> buscarTodas()
	{
		return session().createQuery("FROM ProveedorPlataforma", ProveedorPlataforma.class).list();
	}

	public void insertar(ProveedorPlataforma asignacion)
	{
		session().persist(asignacion);
	}

	public boolean borrar(int id)
	{
		ProveedorPlataforma pp = session().get(ProveedorPlataforma.class, id);
		if(pp == null)
		{
			return false;
		}
		session().remove(pp);
		return true;
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/SoporteServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.function.Supplier;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;

/**
 * Traduce fallos de persistencia (HibernateException o DataAccessException)
 * al DataBaseException que las acciones ya conocen, para no cambiar el
 * contrato hacia los JSP.
 */
abstract class SoporteServicio
{
	protected final <T> T ejecutar(String mensaje, Supplier<T> consulta) throws DataBaseException
	{
		try
		{
			return consulta.get();
		}
		catch(RuntimeException e)
		{
			throw new DataBaseException(mensaje, e);
		}
	}

	protected final void ejecutar(String mensaje, Runnable accion) throws DataBaseException
	{
		try
		{
			accion.run();
		}
		catch(RuntimeException e)
		{
			throw new DataBaseException(mensaje, e);
		}
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.VideojuegoRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class VideojuegoServicio extends SoporteServicio
{
	private final VideojuegoRepositorio repositorio;

	public VideojuegoServicio(VideojuegoRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Videojuego> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar las ofertas de videojuegos", repositorio::buscarTodos);
	}

	public Videojuego buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar la oferta " + id, () -> repositorio.buscarPorId(id));
	}

	public List<Videojuego> filtrarPorProveedor(int cat_prov_id) throws DataBaseException
	{
		return ejecutar("Error al filtrar por proveedor " + cat_prov_id, () -> repositorio.filtrarPorProveedor(cat_prov_id));
	}

	public List<Videojuego> buscarProveedoresQuePuedenSurtir(int cat_vid_id, int cantidadRequerida) throws DataBaseException
	{
		return ejecutar("Error al calcular que proveedores pueden surtir el titulo " + cat_vid_id,
				() -> repositorio.buscarProveedoresQuePuedenSurtir(cat_vid_id, cantidadRequerida));
	}

	public void insertar(Videojuego oferta) throws DataBaseException
	{
		ejecutar("Error al insertar la oferta de videojuego", () -> repositorio.insertar(oferta));
	}

	public void actualizar(Videojuego oferta) throws DataBaseException
	{
		ejecutar("Error al actualizar la oferta " + oferta.getVj_id(), () -> repositorio.actualizar(oferta));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la oferta " + id, () -> repositorio.borrar(id));
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/ProveedorServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.ProveedorRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProveedorServicio extends SoporteServicio
{
	private final ProveedorRepositorio repositorio;

	public ProveedorServicio(ProveedorRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Proveedor> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar proveedores", repositorio::buscarTodos);
	}

	public Proveedor buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar el proveedor " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(Proveedor proveedor) throws DataBaseException
	{
		ejecutar("Error al insertar el proveedor", () -> repositorio.insertar(proveedor));
	}

	public void actualizar(Proveedor proveedor) throws DataBaseException
	{
		ejecutar("Error al actualizar el proveedor " + proveedor.getCat_prov_id(), () -> repositorio.actualizar(proveedor));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar el proveedor " + id, () -> repositorio.borrar(id));
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/PlataformaServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.PlataformaRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class PlataformaServicio extends SoporteServicio
{
	private final PlataformaRepositorio repositorio;

	public PlataformaServicio(PlataformaRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Plataforma> buscarTodas() throws DataBaseException
	{
		return ejecutar("Error al listar plataformas", repositorio::buscarTodas);
	}

	public Plataforma buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar la plataforma " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(Plataforma plataforma) throws DataBaseException
	{
		ejecutar("Error al insertar la plataforma", () -> repositorio.insertar(plataforma));
	}

	public void actualizar(Plataforma plataforma) throws DataBaseException
	{
		ejecutar("Error al actualizar la plataforma " + plataforma.getCat_pla_id(), () -> repositorio.actualizar(plataforma));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la plataforma " + id, () -> repositorio.borrar(id));
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoCatalogoServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.VideojuegoCatalogoRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class VideojuegoCatalogoServicio extends SoporteServicio
{
	private final VideojuegoCatalogoRepositorio repositorio;

	public VideojuegoCatalogoServicio(VideojuegoCatalogoRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<VideojuegoCatalogo> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar el catalogo de videojuegos", repositorio::buscarTodos);
	}

	public VideojuegoCatalogo buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar el titulo " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(VideojuegoCatalogo catalogo) throws DataBaseException
	{
		ejecutar("Error al insertar el titulo en el catalogo", () -> repositorio.insertar(catalogo));
	}

	public void actualizar(VideojuegoCatalogo catalogo) throws DataBaseException
	{
		ejecutar("Error al actualizar el titulo " + catalogo.getCat_vid_id(), () -> repositorio.actualizar(catalogo));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar el titulo " + id, () -> repositorio.borrar(id));
	}
}
```

#### `src/main/java/mx/com/cursodia/javaEE2022/servicio/AsignacionServicio.java` — alta

```java
package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.ProveedorPlataformaRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class AsignacionServicio extends SoporteServicio
{
	private final ProveedorPlataformaRepositorio repositorio;

	public AsignacionServicio(ProveedorPlataformaRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<ProveedorPlataforma> buscarTodas() throws DataBaseException
	{
		return ejecutar("Error al listar asignaciones proveedor-plataforma", repositorio::buscarTodas);
	}

	public void insertar(ProveedorPlataforma asignacion) throws DataBaseException
	{
		ejecutar("Error al insertar la asignacion proveedor-plataforma", () -> repositorio.insertar(asignacion));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la asignacion " + id, () -> repositorio.borrar(id));
	}
}
```

#### `docs/IMPLEMENTACION_SPRING.md` — alta

```markdown
# Implementación de Spring Framework

Fecha: 2026-11-07

Spring entra en este proyecto como contenedor de objetos, como integrador de Hibernate y como dueño de las transacciones. Los front controllers (`*.do`, `*.pro`, `*.pla`, `*.asig`) y los JSP siguen iguales: cada URL sigue resolviendo una acción por nombre de clase. Lo que cambia es quién crea esa acción, quién abre la sesión y quién confirma o revierte la transacción.

Se usa **Spring Framework 5.3.39** (`spring-context`, `spring-web`, `spring-orm`, `spring-tx`). Esa línea habla `javax.servlet` y corre sobre el target **Java 11** del POM (compatible con Tomcat 9). Hibernate sigue en 5.6 con los mapeos XML que ya existían.

## Qué se ganó

- **Un solo ciclo de vida para la base de datos.** `SessionFactory` lo crea Spring al arrancar la aplicación y lo cierra al apagarla. Antes lo construía el inicializador estático de `HibernateHelper`, ajeno al arranque y al apagado del WAR.
- **Inyección de dependencias.** Cada acción declara en su constructor los servicios que necesita. Spring los arma una vez. La acción deja de conocer `SessionFactory`, sesiones y transacciones.
- **Transacciones declarativas.** `@Transactional(rollbackFor = Exception.class)` en los servicios abre, confirma y revierte. Desapareció el bloque `openSession` / `beginTransaction` / `commit` / `rollback` / `close` copiado en cada método de los beans.
- **Traducción de excepciones.** Un fallo de Hibernate sale del repositorio como `DataAccessException`. El servicio lo vuelve a envolver en `DataBaseException`, que es la excepción que las acciones y `Error.jsp` ya entienden.
- **Sesión abierta durante el JSP.** `OpenSessionInViewFilter` mantiene la sesión de Hibernate hasta que termina el render. Las pantallas recorren asociaciones lazy (`oferta.videojuegoCatalogo.plataforma`, proveedor de una asignación, etc.) después de que la acción ya regresó.
- **El Open/Closed de las acciones se conserva.** Un caso de uso nuevo sigue siendo una clase `{Tipo}Accion` en el paquete del dominio, ahora con `@Component`. Ningún controlador se toca: el contenedor la descubre por component scan y `Accion` la pide con `getBean(clase)`.
- **Los beans vuelven a ser el modelo.** `Videojuego`, `Proveedor`, `Plataforma`, `VideojuegoCatalogo` y `ProveedorPlataforma` solo tienen estado, constructores y getters. Hibernate los mapea; no saben persistirse.
- **La misma configuración en consola y en la web.** `HibernatePruebas` levanta `AppConfig` con `AnnotationConfigApplicationContext` y usa `VideojuegoServicio`. Ya no abre un segundo `SessionFactory` a mano.

## Flujo de una petición

1. `ContextLoaderListener` crea el contexto con `AppConfig` al arrancar el WAR.
2. `OpenSessionInViewFilter` abre y ata una sesión al hilo de la petición.
3. El servlet del dominio (`ControladorVideojuegos`, `ControladorProveedores`, `ControladorPlataformas` o `ControladorAsignaciones`) pide la acción al contexto.
4. `Accion.resolver` calcula el nombre `{Tipo}Accion` a partir de la URL y llama a `contexto.getBean(clase)`.
5. La acción llama a un servicio. El proxy de `@Transactional` abre la transacción sobre la sesión actual.
6. El servicio delega en el repositorio, que usa `sessionFactory.getCurrentSession()`.
7. Al salir del servicio, Spring confirma o revierte. El filtro cierra la sesión cuando el JSP ya terminó.

## Clases modificadas

### Resolución de la acción

| Clase | Por qué había que tocarla |
| --- | --- |
| `Accion` | `Class.newInstance()` crea el objeto vacío, así que Spring no puede inyectarle servicios. El resolver sigue deduciendo la clase desde la URL (eso mantiene el OCP) y la obtiene con `ApplicationContext.getBean`. |
| `AccionException` | El mensaje de la excepción ahora describe un fallo al pedir el bean, que es el fallo real del resolver. |
| `AccionVideojuegos` | La fachada del dominio `*.do` tiene que recibir el contexto y pasarlo a `resolver`. El controlador sigue conociendo solo este método. |
| `AccionProveedores` | Igual, para `*.pro`. |
| `AccionPlataformas` | Igual, para `*.pla`. |
| `AccionAsignaciones` | Igual, para `*.asig`. |

### Front controllers

El contenedor de servlets sigue creando estos cuatro servlets (siguen declarados en `web.xml`). Por eso no pueden recibir el contexto por constructor: lo leen del `ServletContext`, que es donde `ContextLoaderListener` lo publica.

| Clase | Por qué había que tocarla |
| --- | --- |
| `ControladorVideojuegos` | Sin el `WebApplicationContext`, `getAccion` no tiene de dónde sacar la acción ya inyectada. |
| `ControladorProveedores` | Misma razón, dominio proveedores. |
| `ControladorPlataformas` | Misma razón, dominio plataformas. |
| `ControladorAsignaciones` | Misma razón, dominio asignaciones. |

### Acciones

Todas las acciones concretas pasaron a `@Component` con constructor explícito. Hacía falta por dos motivos que van juntos: `getBean` solo encuentra beans registrados, y el trabajo de persistencia ya no está en métodos estáticos de los beans. La acción recibe el servicio y llama a ese.

Aunque una acción no toque la base (los dos formularios vacíos), también es `@Component`: si no, el resolver no la encuentra.

| Clase | Servicio que ahora usa | Por qué |
| --- | --- | --- |
| `MostrarVideojuegosAccion` | `VideojuegoServicio`, `ProveedorServicio` | Listaba ofertas y proveedores con llamadas estáticas. |
| `InsertarVideojuegoAccion` | `VideojuegoServicio`, `VideojuegoCatalogoServicio`, `ProveedorServicio` | Armaba la oferta buscando catálogo y proveedor, y luego insertaba, todo en estáticos. |
| `ModificarVideojuegoAccion` | los mismos tres | Igual que insertar, más el id de la oferta. |
| `BorrarVideojuegoAccion` | `VideojuegoServicio` | El borrado era `Videojuego.borrar`. |
| `BuscarProveedoresParaSurtirAccion` | `VideojuegoServicio`, `VideojuegoCatalogoServicio` | La regla de decisión (stock + plataforma autorizada) y el combo de títulos vivían en estáticos. |
| `FiltrarVideojuegosPorProveedorAccion` | `VideojuegoServicio`, `ProveedorServicio` | El `if` de "Seleccionar" se queda en la acción; las consultas se van al servicio. |
| `FormularioEditarVideojuegoAccion` | `VideojuegoServicio`, `VideojuegoCatalogoServicio`, `ProveedorServicio` | Cargaba la oferta y las dos listas del formulario. |
| `FormularioInsertarVideojuegoAccion` | `VideojuegoCatalogoServicio`, `ProveedorServicio` | Cargaba las listas del formulario de alta. |
| `MostrarProveedoresAccion` | `ProveedorServicio` | Listado. |
| `InsertarProveedorAccion` | `ProveedorServicio` | Alta. |
| `ModificarProveedorAccion` | `ProveedorServicio` | Actualización. |
| `BorrarProveedorAccion` | `ProveedorServicio` | Baja. |
| `FormularioEditarProveedorAccion` | `ProveedorServicio` | Carga del registro a editar. |
| `FormularioInsertarProveedorAccion` | ninguno | Solo devuelve el JSP, pero tiene que existir como bean. |
| `MostrarPlataformasAccion` | `PlataformaServicio` | Listado. |
| `InsertarPlataformaAccion` | `PlataformaServicio` | Alta. |
| `ModificarPlataformaAccion` | `PlataformaServicio` | Actualización. |
| `BorrarPlataformaAccion` | `PlataformaServicio` | Baja. |
| `FormularioEditarPlataformaAccion` | `PlataformaServicio` | Carga del registro a editar. |
| `FormularioInsertarPlataformaAccion` | ninguno | Solo devuelve el JSP, pero tiene que existir como bean. |
| `MostrarAsignacionesAccion` | `AsignacionServicio` | Listado de la relación proveedor-plataforma. |
| `InsertarAsignacionAccion` | `AsignacionServicio`, `ProveedorServicio`, `PlataformaServicio` | Resuelve ambos extremos y persiste la asignación. |
| `BorrarAsignacionAccion` | `AsignacionServicio` | Baja. |
| `FormularioInsertarAsignacionAccion` | `ProveedorServicio`, `PlataformaServicio` | Llena los dos combos del formulario. |

### Beans de dominio

Estas cinco clases mezclaban el mapeo de Hibernate con el acceso a datos: cada método abría su sesión contra el singleton estático. Un bean de entidad no puede ser el lugar de la persistencia cuando Spring administra `SessionFactory` y transacciones, porque la entidad es una instancia por renglón y el repositorio es uno solo para toda la aplicación. Sacar los métodos estáticos era la forma de dejar una sola vía de acceso a la base.

| Clase | Qué salió de ella |
| --- | --- |
| `Videojuego` | `buscarTodos`, `buscarPorId`, `filtrarPorProveedor`, `buscarProveedoresQuePuedenSurtir`, `insertar`, `actualizar`, `borrar`. |
| `Proveedor` | `buscarTodos`, `buscarPorId`, `insertar`, `actualizar`, `borrar`. |
| `Plataforma` | `buscarTodas`, `buscarPorId`, `insertar`, `actualizar`, `borrar`. |
| `VideojuegoCatalogo` | `buscarTodos`, `buscarPorId`, `insertar`, `actualizar`, `borrar`. |
| `ProveedorPlataforma` | `buscarTodas`, `insertar`, `borrar`. |

Los XML de mapeo no cambiaron. Hibernate sigue leyendo `Videojuego.xml`, `Proveedor.xml`, `Plataforma.xml`, `VideojuegoCatalogo.xml` y `ProveedorPlataforma.xml`.

### Prueba de consola

| Clase | Por qué había que tocarla |
| --- | --- |
| `HibernatePruebas` | Construía su propio `SessionFactory` y llamaba al estático `Videojuego.buscarProveedoresQuePuedenSurtir`. Ahora arranca `AppConfig` y usa `VideojuegoServicio`. La impresión va dentro de un `TransactionTemplate` porque `toString()` navega asociaciones lazy y, fuera de la web, no hay filtro que mantenga la sesión. |

## Clase eliminada

| Clase | Por qué |
| --- | --- |
| `HibernateHelper` | Era un `SessionFactory` estático, creado en el class loader y sin transacción de Spring. Dejarlo vivo habría mantenido dos fábricas de sesión. Su lugar lo ocupa el bean `sessionFactory` de `AppConfig` (`LocalSessionFactoryBean` sobre `hibernate.cfg.xml`) y `HibernateTransactionManager`. |

## Clases nuevas

Hacían falta porque el código que salió de los beans y de `HibernateHelper` tiene que vivir en objetos que Spring pueda crear, inyectar y envolver con transacciones.

| Clase | Rol |
| --- | --- |
| `config.AppConfig` | `@Configuration`: component scan de acciones, repositorios y servicios; `DataSource`; `SessionFactory`; `HibernateTransactionManager`; traducción de excepciones; `@EnableTransactionManagement`. El DataSource es obligatorio: `HibernateTransactionManager` no puede unwrap el `DriverManagerConnectionProvider` de las viejas propiedades `connection.*` de Hibernate. |
| `repositorio.RepositorioHibernate` | Entrega `getCurrentSession()`. Nadie cierra esa sesión aquí. |
| `repositorio.VideojuegoRepositorio` | Consultas y escrituras de la oferta, incluida la regla de decisión. |
| `repositorio.ProveedorRepositorio` | CRUD de `cat_proveedores`. |
| `repositorio.PlataformaRepositorio` | CRUD de `cat_plataformas`. |
| `repositorio.VideojuegoCatalogoRepositorio` | CRUD de `cat_videojuegos`. |
| `repositorio.ProveedorPlataformaRepositorio` | Listado, alta y baja de `proveedores_plataformas`. |
| `servicio.SoporteServicio` | Convierte un fallo de runtime en `DataBaseException` con el mismo texto que ya veía la acción. |
| `servicio.VideojuegoServicio` | Caso de uso de ofertas, con la frontera transaccional. |
| `servicio.ProveedorServicio` | Caso de uso de proveedores. |
| `servicio.PlataformaServicio` | Caso de uso de plataformas. |
| `servicio.VideojuegoCatalogoServicio` | Caso de uso del catálogo de títulos. |
| `servicio.AsignacionServicio` | Caso de uso de la asignación proveedor-plataforma. |

## Configuración que también cambió

No son clases, y sin estos dos archivos el contenedor no arranca.

| Archivo | Por qué |
| --- | --- |
| `pom.xml` | Declara Spring 5.3.39. Además copia al classpath los XML que viven junto al código (`hibernate.cfg.xml`, los mapeos y `log4j2.xml`). Maven, a diferencia del compilador de Eclipse, no los empaqueta si están bajo `src/main/java` y nadie los declara como recurso. `LocalSessionFactoryBean` los necesita ahí. |
| `web.xml` | `ContextLoaderListener` + `contextConfigLocation` apuntando a `AppConfig`, para que el contexto exista antes que cualquier servlet. `OpenSessionInViewFilter` en `/*`, para que el JSP pueda recorrer las asociaciones lazy con la misma sesión de la petición. |

`hibernate.cfg.xml` se quedó como estaba: URL, usuario, dialecto y mapeos. Spring le añade el `SpringSessionContext` para que `getCurrentSession()` use la sesión de la transacción.

## Cómo se agrega una acción

1. Crear `LoQueSeaAccion` en el paquete del dominio, extendiendo la fachada de ese dominio (`AccionVideojuegos`, etc.).
2. Anotarla con `@Component`.
3. Pedir en el constructor los servicios que el caso de uso necesite.
4. La URL queda `/LoQueSea.do` (o `.pro`, `.pla`, `.asig`). El controlador de ese dominio no se modifica.

## Verificación

- `mvn compile` termina bien con JDK 11 (`--release 11`).
- Al levantar `pruebas.HibernatePruebas`, Spring crea la cadena completa `accion → servicio → repositorio → sessionFactory` y carga `hibernate.cfg.xml`. El arranque se detiene en `Communications link failure` / `Connection refused` contra MySQL en `localhost` si el servicio de MySQL no está levantado.
```

## 4. Ganancia por clase modificada

- `pom.xml`: El WAR compila a Java 11 (Tomcat 9) e incluye Spring context/web/orm/jdbc/tx 5.3.39, compatible con javax.servlet. Los XML de Hibernate quedan en el classpath de Maven.
- `src/main/java/hibernate.cfg.xml`: La conexion JDBC deja de vivir en Hibernate con DriverManager. Spring aporta el DataSource y SpringSessionContext, requisito para HibernateTransactionManager.
- `src/main/webapp/WEB-INF/web.xml`: El contexto Spring existe antes que los servlets. Open Session in View permite que los JSP recorran asociaciones lazy sin LazyInitializationException.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Videojuego.java`: La entidad solo modela la oferta. Consultas, regla de decision y escrituras salen del bean y quedan en repositorio/servicio inyectables.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Proveedor.java`: El proveedor deja de abrir sesiones. Se puede mockear el servicio sin tocar Hibernate.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/Plataforma.java`: La plataforma queda como estado mapeado. El CRUD vive en una sola clase inyectable.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/ProveedorPlataforma.java`: La asignacion deja de persistirse a si misma. Altas y bajas pasan por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/Beans/VideojuegoCatalogo.java`: El catalogo de titulos se desacopla de HibernateHelper y de metodos estaticos.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/Accion.java`: Se conserva el OCP por nombre de URL, pero la instancia sale de Spring y llega con dependencias ya inyectadas.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/AccionException.java`: El error describe el fallo real: la accion no esta registrada como bean en el contenedor.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/AccionVideojuegos.java`: El controlador sigue sin conocer clases concretas; ahora pide el bean al contexto.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/AccionProveedores.java`: Misma fachada OCP, con resolucion por Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/AccionPlataformas.java`: Misma fachada OCP, con resolucion por Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/AccionAsignaciones.java`: Misma fachada OCP, con resolucion por Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/videojuegos/ControladorVideojuegos.java`: El servlet obtiene acciones ya cableadas, sin newInstance y sin conocer servicios.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/proveedores/ControladorProveedores.java`: Igual que el controlador de videojuegos, para el dominio proveedores.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/plataformas/ControladorPlataformas.java`: Igual que el controlador de videojuegos, para el dominio plataformas.
- `src/main/java/mx/com/cursodia/javaEE2022/controlador/asignaciones/ControladorAsignaciones.java`: Igual que el controlador de videojuegos, para el dominio asignaciones.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/MostrarVideojuegosAccion.java`: Lista ofertas y proveedores via servicios inyectados, sin metodos estaticos de los beans.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/InsertarVideojuegoAccion.java`: Arma e inserta la oferta usando servicios; la escritura ocurre dentro de la transaccion del servicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/ModificarVideojuegoAccion.java`: Actualiza la oferta con servicios inyectados; el merge queda en el repositorio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BorrarVideojuegoAccion.java`: El borrado pasa por VideojuegoServicio, con rollback automatico si falla.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/BuscarProveedoresParaSurtirAccion.java`: La regla de decision se consulta por servicio, sin HQL en la accion ni en el bean.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FiltrarVideojuegosPorProveedorAccion.java`: Conserva la decision de filtro en la accion y delega las consultas a servicios.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioEditarVideojuegoAccion.java`: Carga oferta, catalogo y proveedores desde servicios inyectados.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/videojuegos/FormularioInsertarVideojuegoAccion.java`: Carga las listas del formulario de alta desde servicios.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/MostrarProveedoresAccion.java`: El listado de proveedores sale de ProveedorServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/InsertarProveedorAccion.java`: El alta de proveedor pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/ModificarProveedorAccion.java`: La actualizacion de proveedor pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/BorrarProveedorAccion.java`: El borrado de proveedor pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioEditarProveedorAccion.java`: Carga el proveedor a editar desde ProveedorServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/proveedores/FormularioInsertarProveedorAccion.java`: Aunque solo devuelve el JSP, queda como bean para que el resolver de Spring la encuentre.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/MostrarPlataformasAccion.java`: El listado de plataformas sale de PlataformaServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/InsertarPlataformaAccion.java`: El alta de plataforma pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/ModificarPlataformaAccion.java`: La actualizacion de plataforma pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/BorrarPlataformaAccion.java`: El borrado de plataforma pasa por el servicio transaccional.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioEditarPlataformaAccion.java`: Carga la plataforma a editar desde PlataformaServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/plataformas/FormularioInsertarPlataformaAccion.java`: Aunque solo devuelve el JSP, queda como bean para que el resolver de Spring la encuentre.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/MostrarAsignacionesAccion.java`: El listado de asignaciones sale de AsignacionServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/InsertarAsignacionAccion.java`: Resuelve proveedor y plataforma, e inserta la asignacion, todo por servicios.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/BorrarAsignacionAccion.java`: El borrado de asignacion pasa por AsignacionServicio.
- `src/main/java/mx/com/cursodia/javaEE2022/acciones/asignaciones/FormularioInsertarAsignacionAccion.java`: Llena los combos de proveedores y plataformas desde servicios.
- `src/main/java/pruebas/HibernatePruebas.java`: La prueba de consola usa el mismo contenedor que la web. Evita un segundo SessionFactory.
- `src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`: Centraliza DataSource, SessionFactory, transacciones y component scan. El arranque de persistencia deja de depender de un inicializador estatico.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/RepositorioHibernate.java`: Un solo punto para obtener la sesion actual. Los repositorios no abren ni cierran sesiones.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoRepositorio.java`: La regla de decision y el CRUD de ofertas quedan aislados, usando la sesion de la transaccion.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorRepositorio.java`: El acceso a cat_proveedores queda testeable e inyectable.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/PlataformaRepositorio.java`: El acceso a cat_plataformas queda testeable e inyectable.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/VideojuegoCatalogoRepositorio.java`: El acceso a cat_videojuegos queda testeable e inyectable.
- `src/main/java/mx/com/cursodia/javaEE2022/repositorio/ProveedorPlataformaRepositorio.java`: El acceso a proveedores_plataformas queda testeable e inyectable.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/SoporteServicio.java`: Las acciones siguen viendo DataBaseException, sin conocer HibernateException ni DataAccessException.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoServicio.java`: La frontera transaccional de ofertas es declarativa. Commit/rollback deja de copiarse en cada metodo.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/ProveedorServicio.java`: Las operaciones de proveedores corren dentro de una transaccion Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/PlataformaServicio.java`: Las operaciones de plataformas corren dentro de una transaccion Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/VideojuegoCatalogoServicio.java`: Las lecturas del catalogo usan la misma sesion/transaccion que el resto de la peticion.
- `src/main/java/mx/com/cursodia/javaEE2022/servicio/AsignacionServicio.java`: Altas y bajas de asignaciones quedan en una transaccion unica.
- `docs/IMPLEMENTACION_SPRING.md`: Deja documentado el porque de cada cambio y el flujo de una peticion bajo Spring.
- `src/main/java/mx/com/cursodia/javaEE2022/DataBaseH/HibernateHelper.java`: Se elimina el SessionFactory estatico. Queda una sola fabrica, administrada por Spring.

## 5. Resumen global del proyecto

Con estos cambios el proyecto deja de armar su infraestructura a mano. Spring crea el `DataSource`, el `SessionFactory` y las acciones; Hibernate usa la sesion de la transaccion; y los servicios confirman o revierten solas.

Se espera mejorar:

- **Mantenibilidad.** Los beans vuelven a ser entidades. El acceso a datos y los casos de uso quedan en capas distintas.
- **Inyeccion de dependencias.** Las acciones declaran lo que necesitan. Sustituir un servicio o un repositorio no exige tocar el servlet.
- **Transacciones.** Un caso de uso corre en una transaccion declarativa, en lugar de repetir `openSession` / `commit` / `rollback` / `close`.
- **Arranque y apagado.** El ciclo de vida de la persistencia queda atado al WAR, no a un inicializador estatico.
- **Render de JSP.** Open Session in View evita que las asociaciones lazy fallen al pintar listados.
- **Pruebas.** La prueba de consola y la web comparten `AppConfig`. Los servicios se pueden probar con repositorios sustituidos.
- **Despliegue.** El target Java 11 y Spring 5.3 mantienen compatibilidad con Tomcat 9 y `javax.servlet`.
- **Extension.** Una accion nueva sigue siendo una clase `{Tipo}Accion` con `@Component`. Los controladores no cambian.
