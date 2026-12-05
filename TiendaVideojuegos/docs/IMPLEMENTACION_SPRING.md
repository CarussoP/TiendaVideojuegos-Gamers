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
