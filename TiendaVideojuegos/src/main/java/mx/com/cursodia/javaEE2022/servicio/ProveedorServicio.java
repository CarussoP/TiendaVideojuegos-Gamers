package mx.com.cursodia.javaEE2022.servicio;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import mx.com.cursodia.javaEE2022.Beans.Proveedor;
import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;
import mx.com.cursodia.javaEE2022.repositorio.ProveedorRepositorio;

@Service
@Transactional(rollbackFor = Exception.class)
public class ProveedorServicio extends SoporteServicio
{
	private final ProveedorRepositorio repositorio;

	public ProveedorServicio(ProveedorRepositorio repositorio)
	{
		this.repositorio = repositorio;
	}

	public List<Proveedor> buscarTodos() throws DataBaseException
	{
		return ejecutar("Error al listar proveedores", repositorio::buscarTodos);
	}

	public Proveedor buscarPorId(int id) throws DataBaseException
	{
		return ejecutar("Error al buscar el proveedor " + id, () -> repositorio.buscarPorId(id));
	}

	public void insertar(Proveedor proveedor) throws DataBaseException
	{
		ejecutar("Error al insertar el proveedor", () -> repositorio.insertar(proveedor));
	}

	public void actualizar(Proveedor proveedor) throws DataBaseException
	{
		ejecutar("Error al actualizar el proveedor " + proveedor.getCat_prov_id(), () -> repositorio.actualizar(proveedor));
	}

	public boolean borrar(int id) throws DataBaseException
	{
		return ejecutar("Error al borrar el proveedor " + id, () -> repositorio.borrar(id));
	}
}
