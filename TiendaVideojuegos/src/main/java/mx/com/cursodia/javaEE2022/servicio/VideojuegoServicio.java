package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Videojuego;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.VideojuegoRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class VideojuegoServicio extends SoporteServicio
{
	private final VideojuegoRepositorio repositorio;

	public VideojuegoServicio(VideojuegoRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Videojuego> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar las ofertas de videojuegos", repositorio::buscarTodos);
	}

	public Videojuego buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar la oferta " + id, () -> repositorio.buscarPorId(id));
	}

	public List<Videojuego> filtrarPorProveedor(int cat_prov_id) throws DataBaseException
	{
		return ejecutar("Error al filtrar por proveedor " + cat_prov_id, () -> repositorio.filtrarPorProveedor(cat_prov_id));
	}

	public List<Videojuego> buscarProveedoresQuePuedenSurtir(int cat_vid_id, int cantidadRequerida) throws DataBaseException
	{
		return ejecutar("Error al calcular que proveedores pueden surtir el titulo " + cat_vid_id,
				() -> repositorio.buscarProveedoresQuePuedenSurtir(cat_vid_id, cantidadRequerida));
	}

	public void insertar(Videojuego oferta) throws DataBaseException
	{
		ejecutar("Error al insertar la oferta de videojuego", () -> repositorio.insertar(oferta));
	}

	public void actualizar(Videojuego oferta) throws DataBaseException
	{
		ejecutar("Error al actualizar la oferta " + oferta.getVj_id(), () -> repositorio.actualizar(oferta));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la oferta " + id, () -> repositorio.borrar(id));
	}
}
