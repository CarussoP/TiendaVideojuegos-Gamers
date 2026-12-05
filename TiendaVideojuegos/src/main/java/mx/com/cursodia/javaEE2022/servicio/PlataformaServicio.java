package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Plataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.PlataformaRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class PlataformaServicio extends SoporteServicio
{
	private final PlataformaRepositorio repositorio;

	public PlataformaServicio(PlataformaRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Plataforma> buscarTodas() throws DataBaseException
	{
		return ejecutar("Error al listar plataformas", repositorio::buscarTodas);
	}

	public Plataforma buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar la plataforma " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(Plataforma plataforma) throws DataBaseException
	{
		ejecutar("Error al insertar la plataforma", () -> repositorio.insertar(plataforma));
	}

	public void actualizar(Plataforma plataforma) throws DataBaseException
	{
		ejecutar("Error al actualizar la plataforma " + plataforma.getCat_pla_id(), () -> repositorio.actualizar(plataforma));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la plataforma " + id, () -> repositorio.borrar(id));
	}
}
