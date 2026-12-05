package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

@Repository
public class ProveedorPlataformaRepositorio extends DaoTemplate<ProveedorPlataforma>
{
	public ProveedorPlataformaRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
	{
		super(plantilla, ProveedorPlataforma.class, publicador);
	}

	public List<ProveedorPlataforma> buscarTodas()
	{
		return buscarTodos();
	}
}
