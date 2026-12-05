package mx.com.cursodia.javaEE2022.repositorio;

import java.util.List;

import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.stereotype.Repository;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

@Repository
public class VideojuegoRepositorio extends DaoTemplate<Videojuego>
{
	public VideojuegoRepositorio(HibernateTemplate plantilla, EventoTiendaPublicador publicador)
	{
		super(plantilla, Videojuego.class, publicador);
	}

	public List<Videojuego> filtrarPorProveedor(int cat_prov_id)
	{
		return listar("FROM Videojuego v WHERE v.proveedor.cat_prov_id = :idProv", "idProv", cat_prov_id);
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
		return listar(hql, new String[] {"catVidId", "cantidad"}, new Object[] {cat_vid_id, cantidadRequerida});
	}
}
