package mx.com.cursodia.javaEE2022.servicio;

import java.util.function.Supplier;

import mx.com.cursodia.javaEE2022.DataBaseH.DataBaseException;

/**
 * Traduce fallos de persistencia (HibernateException o DataAccessException)
 * al DataBaseException que las acciones ya conocen, para no cambiar el
 * contrato hacia los JSP.
 */
abstract class SoporteServicio
{
	protected final <T> T ejecutar(String mensaje, Supplier<T> consulta) throws DataBaseException
	{
		try
		{
			return consulta.get();
		}
		catch(RuntimeException e)
		{
			throw new DataBaseException(mensaje, e);
		}
	}

	protected final void ejecutar(String mensaje, Runnable accion) throws DataBaseException
	{
		try
		{
			accion.run();
		}
		catch(RuntimeException e)
		{
			throw new DataBaseException(mensaje, e);
		}
	}
}
