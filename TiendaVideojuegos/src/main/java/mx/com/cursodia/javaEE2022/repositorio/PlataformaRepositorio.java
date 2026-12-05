package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

@Repository
public class PlataformaRepositorio extends DaoTemplate<Plataforma>
{
	public PlataformaRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
	{
		super(plantilla, Plataforma.class, publicador);
	}

	public List<Plataforma> buscarTodas()
	{
		return listar("FROM Plataforma ORDER BY cat_pla_nombre");
	}
}
