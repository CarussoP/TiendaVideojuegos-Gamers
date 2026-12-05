package mx.com.cursodia.javaEE2022.cliente;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Unico punto de llamadas HTTP salientes. Concentra RestTemplate y el
 * manejo de RestClientException para que cada cliente no lo copie.
 */
@Component
public class RestPlantilla
{
	private final RestTemplate restTemplate;

	public RestPlantilla(RestTemplate restTemplate)
	{
		this.restTemplate = restTemplate;
	}

	public <T> T get(String url, Class<T> tipo)
	{
		try
		{
			return restTemplate.getForObject(url, tipo);
		}
		catch(RestClientException e)
		{
			throw new RestConsultaException("Error al consultar " + url, e);
		}
	}
}
