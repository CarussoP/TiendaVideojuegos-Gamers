package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

@Repository
public class ProveedorRepositorio extends DaoTemplate<Proveedor>
{
	public ProveedorRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
	{
		super(plantilla, Proveedor.class, publicador);
	}

	@Override
	public List<Proveedor> buscarTodos()
	{
		return listar("FROM Proveedor ORDER BY cat_prov_nombre");
	}
}
