package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.ProveedorPlataforma;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.ProveedorPlataformaRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class AsignacionServicio extends SoporteServicio
{
	private final ProveedorPlataformaRepositorio repositorio;

	public AsignacionServicio(ProveedorPlataformaRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<ProveedorPlataforma> buscarTodas() throws DataBaseException
	{
		return ejecutar("Error al listar asignaciones proveedor-plataforma", repositorio::buscarTodas);
	}

	public void insertar(ProveedorPlataforma asignacion) throws DataBaseException
	{
		ejecutar("Error al insertar la asignacion proveedor-plataforma", () -> repositorio.insertar(asignacion));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar la asignacion " + id, () -> repositorio.borrar(id));
	}
}
