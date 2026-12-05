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
