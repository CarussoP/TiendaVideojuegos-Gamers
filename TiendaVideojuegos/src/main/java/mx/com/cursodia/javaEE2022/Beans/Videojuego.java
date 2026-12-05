package mx.com.cursodia.javaEE2022.Beans;

/**
 * La OFERTA de un proveedor sobre un titulo del catalogo: a que precio lo
 * compra la tienda, a que precio lo vende, y cuanta cantidad tiene ese
 * proveedor en particular. Mapea la tabla "videojuego" (singular).
 *
 * En el esquema de 2 tablas (gamers2.sql) "Videojuego" era el titulo mismo.
 * Al escalar a multiples proveedores, el titulo se separo en
 * {@link VideojuegoCatalogo} y esta clase paso a representar el renglon de
 * "quien lo vende y en que condiciones".
 *
 * La persistencia vive en VideojuegoRepositorio / VideojuegoServicio: esta
 * clase es solo el estado que Hibernate mapea.
 */
public class Videojuego
{
	private int vj_id;
	private VideojuegoCatalogo videojuegoCatalogo;
	private Proveedor proveedor;
	private float vj_precio_compra;
	private float vj_precio_venta;
	private int vj_cantidad;

	public Videojuego() {}

	public Videojuego(VideojuegoCatalogo videojuegoCatalogo, Proveedor proveedor, float vj_precio_compra, float vj_precio_venta, int vj_cantidad)
	{
		this.videojuegoCatalogo = videojuegoCatalogo;
		this.proveedor = proveedor;
		this.vj_precio_compra = vj_precio_compra;
		this.vj_precio_venta = vj_precio_venta;
		this.vj_cantidad = vj_cantidad;
	}

	public int getVj_id() { return vj_id; }
	public void setVj_id(int vj_id) { this.vj_id = vj_id; }

	public VideojuegoCatalogo getVideojuegoCatalogo() { return videojuegoCatalogo; }
	public void setVideojuegoCatalogo(VideojuegoCatalogo videojuegoCatalogo) { this.videojuegoCatalogo = videojuegoCatalogo; }

	public Proveedor getProveedor() { return proveedor; }
	public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }

	public float getVj_precio_compra() { return vj_precio_compra; }
	public void setVj_precio_compra(float vj_precio_compra) { this.vj_precio_compra = vj_precio_compra; }

	public float getVj_precio_venta() { return vj_precio_venta; }
	public void setVj_precio_venta(float vj_precio_venta) { this.vj_precio_venta = vj_precio_venta; }

	public int getVj_cantidad() { return vj_cantidad; }
	public void setVj_cantidad(int vj_cantidad) { this.vj_cantidad = vj_cantidad; }

	@Override
	public String toString()
	{
		return "vj_id: " + vj_id
				+ ", titulo: " + (videojuegoCatalogo != null ? videojuegoCatalogo.getCat_vid_nombre() : "N/A")
				+ ", proveedor: " + (proveedor != null ? proveedor.getCat_prov_nombre() : "N/A")
				+ ", vj_precio_compra: " + vj_precio_compra
				+ ", vj_precio_venta: " + vj_precio_venta
				+ ", vj_cantidad: " + vj_cantidad;
	}
}
