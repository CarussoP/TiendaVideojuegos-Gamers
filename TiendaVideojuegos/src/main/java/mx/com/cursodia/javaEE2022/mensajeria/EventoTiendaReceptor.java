package mx.com.cursodia.javaEE2022.mensajeria;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

/**
 * Consume la cola de eventos. El contenedor de Spring abre y cierra la
 * sesion JMS; aqui solo se registra el mensaje.
 */
@Component
public class EventoTiendaReceptor
{
	private static final Logger LOG = LogManager.getLogger(EventoTiendaReceptor.class);

	@JmsListener(destination = EventoTiendaPublicador.COLA)
	public void recibir(String mensaje)
	{
		LOG.info("Evento de tienda: {}", mensaje);
	}
}
