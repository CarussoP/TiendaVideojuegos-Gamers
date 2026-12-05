package mx.com.cursodia.javaEE2022.cliente;

/**
 * Vista JSON de una oferta. Evita serializar el grafo lazy de Hibernate
 * y deja un contrato estable para RestTemplate.
 */
public class OfertaJson
{
	private int vj_id;
	private String titulo;
	private String proveedor;
	private float vj_precio_compra;
	private float vj_precio_venta;
	private int vj_cantidad;

	public int getVj_id() { return vj_id; }
	public void setVj_id(int vj_id) { this.vj_id = vj_id; }

	public String getTitulo() { return titulo; }
	public void setTitulo(String titulo) { this.titulo = titulo; }

	public String getProveedor() { return proveedor; }
	public void setProveedor(String proveedor) { this.proveedor = proveedor; }

	public float getVj_precio_compra() { return vj_precio_compra; }
	public void setVj_precio_compra(float vj_precio_compra) { this.vj_precio_compra = vj_precio_compra; }

	public float getVj_precio_venta() { return vj_precio_venta; }
	public void setVj_precio_venta(float vj_precio_venta) { this.vj_precio_venta = vj_precio_venta; }

	public int getVj_cantidad() { return vj_cantidad; }
	public void setVj_cantidad(int vj_cantidad) { this.vj_cantidad = vj_cantidad; }
}
