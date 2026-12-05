package mx.com.cursodia.javaEE2022.cliente;

/**
 * Fallo de una consulta HTTP hecha con RestTemplate.
 */
public class RestConsultaException extends RuntimeException
{
	private static final long serialVersionUID = 1L;

	public RestConsultaException(String message, Throwable cause)
	{
		super(message, cause);
	}
}
