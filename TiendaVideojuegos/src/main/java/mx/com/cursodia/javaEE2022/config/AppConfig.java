package mx.com.cursodia.javaEE2022.config;

import javax.jms.ConnectionFactory;
import javax.sql.DataSource;

import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.GsonHttpMessageConverter;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.orm.hibernate5.HibernateTemplate;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.orm.hibernate5.LocalSessionFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.client.RestTemplate;

import mx.com.cursodia.javaEE2022.mensajeria.EventoTiendaPublicador;

/**
 * Raiz del contenedor de Spring. El DataSource, el SessionFactory, las
 * plantillas (HibernateTemplate, RestTemplate, JmsTemplate) y las
 * transacciones nacen aqui y se inyectan donde hacen falta.
 *
 * HibernateTransactionManager exige un javax.sql.DataSource. Las propiedades
 * connection.* de hibernate.cfg.xml usan DriverManagerConnectionProvider, que
 * no se puede unwrap a DataSource; por eso la conexion vive aqui.
 */
@Configuration
@ComponentScan(basePackages = {
		"mx.com.cursodia.javaEE2022.acciones",
		"mx.com.cursodia.javaEE2022.repositorio",
		"mx.com.cursodia.javaEE2022.servicio",
		"mx.com.cursodia.javaEE2022.cliente",
		"mx.com.cursodia.javaEE2022.mensajeria"
})
@EnableTransactionManagement
@EnableJms
public class AppConfig
{
	@Bean
	public DataSource dataSource()
	{
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
		dataSource.setUrl("jdbc:mysql://localhost/gamers?serverTimezone=UTC");
		dataSource.setUsername("root");
		dataSource.setPassword("");
		return dataSource;
	}

	@Bean
	public LocalSessionFactoryBean sessionFactory(DataSource dataSource)
	{
		LocalSessionFactoryBean factory = new LocalSessionFactoryBean();
		factory.setDataSource(dataSource);
		factory.setConfigLocation(new ClassPathResource("hibernate.cfg.xml"));
		return factory;
	}

	/**
	 * Plantilla de acceso a Hibernate. DaoTemplate la recibe por constructor
	 * y concentra ahi el CRUD.
	 */
	@Bean
	public HibernateTemplate hibernateTemplate(SessionFactory sessionFactory)
	{
		return new HibernateTemplate(sessionFactory);
	}

	@Bean
	public HibernateTransactionManager transactionManager(SessionFactory sessionFactory, DataSource dataSource)
	{
		HibernateTransactionManager tx = new HibernateTransactionManager();
		tx.setSessionFactory(sessionFactory);
		tx.setDataSource(dataSource);
		return tx;
	}

	@Bean
	public PersistenceExceptionTranslationPostProcessor exceptionTranslation()
	{
		return new PersistenceExceptionTranslationPostProcessor();
	}

	/**
	 * Cliente HTTP de Spring. Timeouts fijos y conversion JSON con Gson,
	 * para que ningun cliente arme su propio HttpURLConnection.
	 */
	@Bean
	public RestTemplate restTemplate()
	{
		SimpleClientHttpRequestFactory peticiones = new SimpleClientHttpRequestFactory();
		peticiones.setConnectTimeout(3000);
		peticiones.setReadTimeout(5000);
		RestTemplate restTemplate = new RestTemplate(peticiones);
		restTemplate.getMessageConverters().add(0, new GsonHttpMessageConverter());
		return restTemplate;
	}

	/**
	 * Broker JMS embebido en el mismo JVM. El transporte vm:// evita abrir
	 * el puerto 61616 y no exige un ActiveMQ instalado aparte.
	 */
	@Bean(initMethod = "start", destroyMethod = "stop")
	public BrokerService brokerService() throws Exception
	{
		BrokerService broker = new BrokerService();
		broker.setBrokerName("tienda-broker");
		broker.setPersistent(false);
		broker.setUseJmx(false);
		return broker;
	}

	@Bean(destroyMethod = "destroy")
	public ConnectionFactory connectionFactory(BrokerService brokerService)
	{
		ActiveMQConnectionFactory amq = new ActiveMQConnectionFactory("vm://tienda-broker");
		CachingConnectionFactory cache = new CachingConnectionFactory(amq);
		cache.setSessionCacheSize(10);
		return cache;
	}

	/**
	 * Plantilla JMS. El destino por defecto es la cola de eventos de la
	 * tienda; el publicador solo llama convertAndSend.
	 */
	@Bean
	public JmsTemplate jmsTemplate(ConnectionFactory connectionFactory)
	{
		JmsTemplate jmsTemplate = new JmsTemplate(connectionFactory);
		jmsTemplate.setDefaultDestinationName(EventoTiendaPublicador.COLA);
		return jmsTemplate;
	}

	@Bean
	public DefaultJmsListenerContainerFactory jmsListenerContainerFactory(ConnectionFactory connectionFactory)
	{
		DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
		factory.setConnectionFactory(connectionFactory);
		return factory;
	}
}
