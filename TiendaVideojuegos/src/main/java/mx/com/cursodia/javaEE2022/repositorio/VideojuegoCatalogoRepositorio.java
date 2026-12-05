package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

@Repository
public class VideojuegoCatalogoRepositorio extends DaoTemplate<VideojuegoCatalogo>
{
	public VideojuegoCatalogoRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
	{
		super(plantilla, VideojuegoCatalogo.class, publicador);
	}

	@Override
	public List<VideojuegoCatalogo> buscarTodos()
	{
		return listar("FROM VideojuegoCatalogo ORDER BY cat_vid_nombre");
	}
}
