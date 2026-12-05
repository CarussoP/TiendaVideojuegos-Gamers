# Implementacion hasta el sprint 1.1

Fecha UTC del checkpoint: `2026-12-05T17:34:24Z`  
Version: `0.4.0-20261205T173424Z`  
Branch: `checkpoint/0.4.0-spring-framework-templates`

Este documento resume la implementacion **hasta el sprint 1.1**, tomando como fuente los MD creados en `docs/`:

| Fuente | Rol |
| --- | --- |
| [`IMPLEMENTACION_SPRING.md`](IMPLEMENTACION_SPRING.md) | Reporte del sprint 1: contenedor Spring, Hibernate y transacciones |
| [`sprint/sprint_1_SpringFramework_20261205T164820Z.md`](sprint/sprint_1_SpringFramework_20261205T164820Z.md) | Diff y ganancia por clase del sprint 1 |
| [`sprint/sprint_1.1_SpringTemplates_20261205T170552Z.md`](sprint/sprint_1.1_SpringTemplates_20261205T170552Z.md) | Primer reporte del sprint 1.1 (`DaoTemplate`) |
| [`sprint/sprint_1.1_SpringTemplates_20261205T170808Z.md`](sprint/sprint_1.1_SpringTemplates_20261205T170808Z.md) | Reporte vigente del sprint 1.1 (DaoTemplate + RestTemplate + HibernateTemplate + JmsTemplate) |
| [`sprint/SPRINT_ACTUAL.md`](sprint/SPRINT_ACTUAL.md) | Sprint en curso al congelar este checkpoint |

No se reescriben aqui los diffs. El detalle clase por clase y los bloques unified estan en esos reportes.

---

## 1. Punto de partida

El ultimo checkpoint documentado es `0.3.0` (`checkpoint/0.3.0-mvc-dao-isp-jpa`): MVC + Command/OCP + DAO + ISP + JPA, con API JSON de ofertas.

El working tree de `main` desde el que nace este snapshot **no** partio de esa branch JPA. Partio del respaldo `0.1.0` (Hibernate XML y persistencia en los beans) y sobre ese estado se aplicaron los sprints 1 y 1.1.

Por eso, al comparar contra `0.3.0`, este checkpoint:

- deja de usar JPA (`@Entity`, `persistence.xml`, `JpaHelper`, `dao.jpa`)
- vuelve a mapeos XML de Hibernate 5
- sustituye `DaoFactory` e interfaces ISP por repositorios Spring + servicios
- recupera una API JSON mas pequena (`GET /api/ofertas`) pensada para `RestTemplate`

Eso es el diff real entre el ultimo snapshot publicado y el estado actual. Los sprints 1 y 1.1, vistos desde `0.1.0`, son la introduccion de Spring y de sus plantillas.

---

## 2. Sprint 1 — Spring Framework

Objetivo: que el contenedor cree las acciones, administre el `SessionFactory` y sea dueno de las transacciones, sin cambiar URLs (`*.do`, `*.pro`, `*.pla`, `*.asig`) ni JSP.

Que cambio, segun `IMPLEMENTACION_SPRING.md` y el reporte del sprint 1:

- Spring **5.3.39** (`spring-context`, `spring-web`, `spring-orm`, `spring-jdbc`, `spring-tx`), Java 11, Tomcat 9 / `javax.servlet`
- `AppConfig`: `DataSource`, `LocalSessionFactoryBean`, `HibernateTransactionManager`, `@EnableTransactionManagement`
- `ContextLoaderListener` + `OpenSessionInViewFilter` en `web.xml`
- Acciones `@Component` con servicios por constructor; `Accion.resolver` pide el bean al contexto
- Servicios `@Transactional` que traducen fallos a `DataBaseException` (`SoporteServicio`)
- Repositorios por dominio; los beans vuelven a ser solo el modelo
- Sale `HibernateHelper` (SessionFactory estatico)
- `HibernatePruebas` arranca el mismo `AppConfig`

Ganancia: un ciclo de vida de BD, inyeccion de dependencias, transacciones declarativas y sesion abierta durante el render del JSP.

---

## 3. Sprint 1.1 — Spring Templates

Objetivo: preservar DRY con las plantillas de Spring. El reporte vigente es `sprint_1.1_SpringTemplates_20261205T170808Z.md`.

### DaoTemplate + HibernateTemplate

- `DaoTemplate<T>` concentra `buscarPorId`, `buscarTodos`, `insertar`, `actualizar` y `borrar`
- Cada repositorio concreto solo declara su entidad y, si hace falta, su consulta de dominio (orden, filtro, regla de decision)
- `HibernateTemplate` obtiene la sesion de la transaccion, no la cierra y traduce `HibernateException` a `DataAccessException`
- Sale `RepositorioHibernate`, que solo entregaba `getCurrentSession()` y obligaba a repetir el CRUD

### RestTemplate

- Bean `RestTemplate` con timeouts y `GsonHttpMessageConverter`
- `RestPlantilla` es el unico GET HTTP y el unico `catch` de `RestClientException`
- `OfertasRestCliente` arma `/api/ofertas` y delega en `RestPlantilla`
- `OfertasApiServlet` + `JsonUtil` + `OfertaJson` publican el listado JSON
- `HibernatePruebas` puede llamar al cliente si se pasa la URL base de Tomcat

### JmsTemplate

- Broker embebido ActiveMQ Classic `vm://tienda-broker` (sin puerto 61616 ni instalacion aparte)
- `CachingConnectionFactory` + `JmsTemplate` con destino por defecto `tienda.eventos`
- `EventoTiendaPublicador` es el unico `convertAndSend`
- `DaoTemplate` avisa despues de cada alta, actualizacion o baja
- `EventoTiendaReceptor` registra el mensaje con `@JmsListener`

Ganancia: un cambio de CRUD, de timeout HTTP o de cola se hace en un sitio. Las pantallas JSP siguen iguales.

---

## 4. Arquitectura congelada en 0.4.0

```
Navegador (JSP)
    -> Front controller (*.do / *.pro / *.pla / *.asig)
        -> Accion (@Component, getBean)
            -> Servicio (@Transactional)
                -> Repositorio (DaoTemplate + HibernateTemplate)
                    -> Hibernate SessionFactory (Spring) -> MySQL

GET /api/ofertas -> OfertasApiServlet -> VideojuegoServicio -> JSON
OfertasRestCliente -> RestPlantilla -> RestTemplate -> /api/ofertas

DaoTemplate (escritura) -> EventoTiendaPublicador -> JmsTemplate -> cola tienda.eventos
                                                              -> EventoTiendaReceptor
```

---

## 5. Verificacion registrada en los reportes

- `mvn compile` termina bien con target Java 11
- El contexto de `AppConfig` resuelve `HibernateTemplate`, `RestTemplate` y `JmsTemplate`
- Un `convertAndSend` de prueba llega a `EventoTiendaReceptor`
- MySQL `gamers` sigue siendo requisito para las consultas de ofertas

---

## 6. Que no entra en este checkpoint

- Merge o Pull Request hacia `main` (politica de snapshots)
- Autenticacion de usuarios
- Suite de tests automatizados
- Broker JMS externo: el de este estado es embebido
