package mx.com.cursodia.javaEE2022.cliente;

import org.springframework.stereotype.Component;

/**
 * Cliente de la API de ofertas. Solo arma la URL; el GET y los errores
 * viven en RestPlantilla.
 */
@Component
public class OfertasRestCliente
{
	private final RestPlantilla restPlantilla;

	public OfertasRestCliente(RestPlantilla restPlantilla)
	{
		this.restPlantilla = restPlantilla;
	}

	public OfertaJson[] listar(String baseUrl)
	{
		String raiz = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
		return restPlantilla.get(raiz + "/api/ofertas", OfertaJson[].class);
	}
}
