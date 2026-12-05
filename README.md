# Tienda de Videojuegos "Gamers"

Aplicación web Java EE para gestionar el catálogo, proveedores, plataformas y ofertas de una tienda de videojuegos.

| Campo | Valor |
|-------|--------|
| **Versión** | `0.4.0-20261205T173424Z` |
| **Última actualización** | `2026-12-05T17:34:24Z` |
| **Branch** | `checkpoint/0.4.0-spring-framework-templates` |
| **Artifact** | `TiendaVideojuegos` (WAR) |
| **Lenguaje** | Java 11 |
| **Empaquetado** | Maven WAR |

## Checkpoint Git

Cada branch de checkpoint **congela** el estado del proyecto. No se hace merge ni Pull Request hacia `main`.

| Versión | Branch | Congela |
|---------|--------|---------|
| `0.1.0` | `main` | Respaldo inicial |
| `0.2.0` | `refactor/isp-dao` | Antes de ISP + DAO |
| `0.3.0` | `checkpoint/0.3.0-mvc-dao-isp-jpa` | MVC + Command/OCP + DAO + ISP + JPA |
| `0.4.0` | `checkpoint/0.4.0-spring-framework-templates` | Spring Framework (sprint 1) + Spring Templates (sprint 1.1) |

## Patrones implementados (`0.4.0`)

- **MVC** — controladores + acciones + JSP
- **Command** + **OCP** — `Accion` resuelta por nombre de clase; el bean sale de Spring
- **IoC / DI** — `AppConfig`, `@Component`, `@Service`, `@Repository`
- **Transacciones declarativas** — `@Transactional` + `HibernateTransactionManager`
- **Repository** + **DaoTemplate** — CRUD DRY sobre `HibernateTemplate`
- **Spring Templates** — `HibernateTemplate`, `RestTemplate`, `JmsTemplate`
- **API JSON de lectura** — `GET /api/ofertas`

## Estado actual (resumen)

- Hibernate 5 con mapeos XML; `SessionFactory` y conexión en Spring
- UI JSP + Bootstrap 5.2 + modo oscuro + branding "Gamers"
- Open Session in View para asociaciones lazy en el JSP
- Eventos JMS de escritura en la cola `tienda.eventos` (broker embebido)

## Módulos

| Módulo | Extensión URL | Función |
|--------|---------------|---------|
| Ofertas / Videojuegos | `*.do` | CRUD de ofertas |
| Regla de decisión | `BuscarProveedoresParaSurtir.do` | Proveedores que pueden surtir |
| Proveedores | `*.pro` | CRUD de catálogo |
| Plataformas | `*.pla` | CRUD de plataformas |
| Asignaciones | `*.asig` | Relación proveedor–plataforma |
| API ofertas | `GET /api/ofertas` | Listado JSON para `RestTemplate` |

## Stack técnico

- Java Servlet API 4 / JSP / JSTL
- Spring Framework 5.3.39
- Hibernate 5.6 + MySQL Connector 8
- ActiveMQ Classic 5.18.7 (embebido)
- Gson 2.10.1
- Log4j2
- Bootstrap 5.2 (CDN)
- Maven (`packaging: war`)

## Documentación de esta branch

- [docs/ESTADO_ACTUAL.md](docs/ESTADO_ACTUAL.md) — estado congelado y diff vs `0.3.0`
- [TiendaVideojuegos/docs/IMPLEMENTACION_HASTA_SPRINT_1.1.md](TiendaVideojuegos/docs/IMPLEMENTACION_HASTA_SPRINT_1.1.md) — implementación hasta el sprint 1.1
- [TiendaVideojuegos/docs/IMPLEMENTACION_SPRING.md](TiendaVideojuegos/docs/IMPLEMENTACION_SPRING.md) — sprint 1
- [TiendaVideojuegos/docs/sprint/sprint_1_SpringFramework_20261205T164820Z.md](TiendaVideojuegos/docs/sprint/sprint_1_SpringFramework_20261205T164820Z.md) — reporte sprint 1
- [TiendaVideojuegos/docs/sprint/sprint_1.1_SpringTemplates_20261205T170808Z.md](TiendaVideojuegos/docs/sprint/sprint_1.1_SpringTemplates_20261205T170808Z.md) — reporte sprint 1.1

## Requisitos para ejecutar

1. JDK 11+
2. Maven 3.x
3. Tomcat 9 (Servlet 4 / `javax`)
4. MySQL con base de datos `gamers`

### Configuración de BD

La conexión vive en `TiendaVideojuegos/src/main/java/mx/com/cursodia/javaEE2022/config/AppConfig.java`:

- URL: `jdbc:mysql://localhost/gamers?serverTimezone=UTC`
- Usuario: `root`

Ajusta usuario y contraseña según el entorno local.

### Build y despliegue

```bash
cd TiendaVideojuegos
mvn clean package
# Desplegar el WAR generado en target/ en Tomcat 9
```
