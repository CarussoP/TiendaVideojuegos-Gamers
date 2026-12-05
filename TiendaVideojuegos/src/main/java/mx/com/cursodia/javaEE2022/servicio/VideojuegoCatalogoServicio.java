package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.VideojuegoCatalogo;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.VideojuegoCatalogoRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class VideojuegoCatalogoServicio extends SoporteServicio
{
	private final VideojuegoCatalogoRepositorio repositorio;

	public VideojuegoCatalogoServicio(VideojuegoCatalogoRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<VideojuegoCatalogo> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar el catalogo de videojuegos", repositorio::buscarTodos);
	}

	public VideojuegoCatalogo buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar el titulo " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(VideojuegoCatalogo catalogo) throws DataBaseException
	{
		ejecutar("Error al insertar el titulo en el catalogo", () -> repositorio.insertar(catalogo));
	}

	public void actualizar(VideojuegoCatalogo catalogo) throws DataBaseException
	{
		ejecutar("Error al actualizar el titulo " + catalogo.getCat_vid_id(), () -> repositorio.actualizar(catalogo));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar el titulo " + id, () -> repositorio.borrar(id));
	}
}
