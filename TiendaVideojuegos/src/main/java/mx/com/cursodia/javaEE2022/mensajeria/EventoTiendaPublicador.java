package mx.com.cursodia.javaEE2022.mensajeria;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

/**
 * Unico punto de publicacion JMS. DaoTemplate avisa aqui despues de cada
 * alta, actualizacion o baja; nadie mas arma un MessageProducer.
 */
@Component
public class EventoTiendaPublicador
{
	public static final String COLA = "tienda.eventos";

	private final JmsTemplate jmsTemplate;

	public EventoTiendaPublicador(JmsTemplate jmsTemplate)
	{
		this.jmsTemplate = jmsTemplate;
	}

	public void publicar(String mensaje)
	{
		jmsTemplate.convertAndSend(mensaje);
	}
}
