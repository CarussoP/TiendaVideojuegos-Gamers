# Estado actual del proyecto — Tienda Videojuegos "Gamers"

**Versión:** `0.4.0-20261205T173424Z`  
**Última actualización (UTC):** `2026-12-05T17:34:24Z`  
**Branch de checkpoint:** `checkpoint/0.4.0-spring-framework-templates`  
**Formato de versión:** `MAJOR.MINOR.PATCH-YYYYMMDDTHHMMSSZ`

> Esta branch **congela** el estado del proyecto al cerrar los sprints **1 (Spring Framework)** y **1.1 (Spring Templates)**.  
> Inventario general de checkpoints: `docs/BRANCHES.md` en `main`.

---

## 1. Qué es este proyecto

Aplicación web de **back-office** para una tienda de videojuegos llamada **Gamers**. Administra catálogos, proveedores, plataformas, asignaciones proveedor–plataforma y **ofertas**.

Origen académico: curso **Java EE 2022** (`mx.com.cursodia.javaEE2022`).

---

## 2. Historial de versiones / branches de checkpoint

| Versión | Branch | Qué congela |
|---------|--------|-------------|
| `0.1.0-20260815T175153Z` | `main` | Respaldo inicial (Hibernate XML, persistencia en beans) |
| `0.2.0-20260912T174933Z` | `refactor/isp-dao` | Checkpoint **antes** de ISP + DAO |
| `0.3.0-20261017T173923Z` | `checkpoint/0.3.0-mvc-dao-isp-jpa` | MVC + Command/OCP + DAO + ISP + JPA |
| `0.4.0-20261205T173424Z` | `checkpoint/0.4.0-spring-framework-templates` | Spring Framework (sprint 1) + Spring Templates (sprint 1.1) |

| Concepto | Valor |
|----------|--------|
| Versión anterior | `0.3.0-20261017T173923Z` |
| Versión actual | `0.4.0-20261205T173424Z` |
| Archivo de versión | [`VERSION`](../VERSION) |

---

## 3. Diff vs versión anterior (`0.3.0`)

Comparación: `checkpoint/0.3.0-mvc-dao-isp-jpa` → estado actual de esta branch.

### Qué se retira respecto de 0.3.0

| Pieza 0.3.0 | Motivo en 0.4.0 |
|-------------|-----------------|
| JPA (`@Entity`, `persistence.xml`, `JpaHelper`) | Persistencia vuelve a Hibernate XML; el `SessionFactory` lo crea Spring |
| `dao.interfaces` + `dao.jpa` + `DaoFactory` | El acceso a datos pasa a repositorios Spring + `DaoTemplate` |
| API JSON completa de Ofertas (`OfertaDtoMapper`, CORS, CRUD REST) | Queda un `GET /api/ofertas` para que `RestTemplate` tenga destino |

### Qué entra respecto de 0.3.0

| Pieza 0.4.0 | Rol |
|-------------|-----|
| Spring 5.3.39 | Contenedor, web, ORM, JDBC, TX, JMS |
| `AppConfig` | DataSource, SessionFactory, plantillas, transacciones |
| Acciones `@Component` | El resolver pide el bean; deja `Class.newInstance()` |
| Servicios `@Transactional` | Frontera de caso de uso y `DataBaseException` |
| `DaoTemplate` + `HibernateTemplate` | CRUD DRY |
| `RestTemplate` + `RestPlantilla` | HTTP saliente DRY |
| `JmsTemplate` + broker `vm://tienda-broker` | Eventos de escritura DRY |
| Java 11 | Compatible con Tomcat 9 |
| Docs de sprint en `TiendaVideojuegos/docs/` | Reportes 1 y 1.1 |

La documentacion narrativa de esos sprints esta en [`TiendaVideojuegos/docs/IMPLEMENTACION_HASTA_SPRINT_1.1.md`](../TiendaVideojuegos/docs/IMPLEMENTACION_HASTA_SPRINT_1.1.md).

---

## 4. Patrones e implementaciones en esta versión

| Patrón / principio | Dónde vive | Rol |
|--------------------|------------|-----|
| **MVC** | `controlador/` + `acciones/` + JSP | Presentación / control / datos |
| **Command** + **OCP** | `Accion.resolver` + `{Tipo}Accion` | URL → acción; acción nueva no toca el controlador |
| **IoC / DI** | `AppConfig` + constructores | Spring crea acciones, servicios y repositorios |
| **Service layer** | `servicio.*` | Casos de uso y transacciones |
| **Repository** | `repositorio.*` | Persistencia fuera de los beans |
| **Template Method (Spring Templates)** | `HibernateTemplate`, `RestTemplate`, `JmsTemplate` | Boilerplate de sesión, HTTP y JMS en un sitio |
| **DAO Template** | `DaoTemplate<T>` | CRUD genérico |
| **Open Session in View** | `OpenSessionInViewFilter` | Lazy en el JSP |
| **DTO JSON** | `OfertaJson` | Contrato REST sin exponer el grafo lazy |

### Arquitectura vigente

```
Navegador (JSP + Bootstrap)
        │
        ▼
Controlador (Servlet por dominio)
        │  Accion desde ApplicationContext
        ▼
Accion concreta (@Component)
        │
        ▼
Servicio (@Transactional)
        │
        ▼
Repositorio (DaoTemplate / HibernateTemplate)
        │
        ▼
Hibernate XML + MySQL (gamers)
```

`GET /api/ofertas` sirve JSON. `OfertasRestCliente` lo consume con `RestTemplate`. Cada escritura de `DaoTemplate` publica en la cola `tienda.eventos`.

---

## 5. Dependencias principales

| Librería | Versión |
|----------|---------|
| Spring Framework | 5.3.39 |
| hibernate-core | 5.6.15.Final |
| mysql-connector-java | 8.0.31 |
| ActiveMQ Classic | 5.18.7 |
| Gson | 2.10.1 |
| log4j-core | 2.17.1 |
| javax.servlet-api | 4.0.1 (provided) |

Compilación: **Java 11**. Empaquetado: **WAR**.

---

## 6. Limitaciones conocidas

- Credenciales locales (`root` / sin contraseña) en `AppConfig`
- Broker JMS embebido, no un ActiveMQ de red
- Sin autenticación de usuarios
- Pruebas manuales en `pruebas`, no suite automatizada
- `hibernate.cfg.xml` y `AppConfig` deben alinearse con el MySQL local

---

## 7. Cómo reproducir

1. MySQL con BD `gamers`.
2. JDK 11+ y Maven.
3. `mvn clean package` en `TiendaVideojuegos/`.
4. Desplegar el WAR en Tomcat 9.
5. Pantallas habituales (`MostrarVideojuegos.do`, etc.) y `GET /api/ofertas`.

---

*Checkpoint `0.4.0-20261205T173424Z` — sprints 1 y 1.1.*
