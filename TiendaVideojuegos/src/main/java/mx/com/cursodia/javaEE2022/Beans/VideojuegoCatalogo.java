package mx.com.cursodia.javaEE2022.Beans;

/**
 * Catalogo de titulos (el "producto" en abstracto: nombre + plataforma).
 * Mapea la tabla cat_videojuegos. Distinto de {@link Videojuego}, que es la
 * OFERTA concreta de un proveedor sobre uno de estos titulos (precio, stock).
 *
 * La persistencia vive en VideojuegoCatalogoRepositorio / VideojuegoCatalogoServicio.
 */
public class VideojuegoCatalogo
{
	private int cat_vid_id;
	private String cat_vid_nombre;
	private Plataforma plataforma;
	private int cat_vid_inventario;

	public VideojuegoCatalogo() {}

	public VideojuegoCatalogo(String cat_vid_nombre, Plataforma plataforma, int cat_vid_inventario)
	{
		this.cat_vid_nombre = cat_vid_nombre;
		this.plataforma = plataforma;
		this.cat_vid_inventario = cat_vid_inventario;
	}

	public int getCat_vid_id() { return cat_vid_id; }
	public void setCat_vid_id(int cat_vid_id) { this.cat_vid_id = cat_vid_id; }

	public String getCat_vid_nombre() { return cat_vid_nombre; }
	public void setCat_vid_nombre(String cat_vid_nombre) { this.cat_vid_nombre = cat_vid_nombre; }

	public Plataforma getPlataforma() { return plataforma; }
	public void setPlataforma(Plataforma plataforma) { this.plataforma = plataforma; }

	public int getCat_vid_inventario() { return cat_vid_inventario; }
	public void setCat_vid_inventario(int cat_vid_inventario) { this.cat_vid_inventario = cat_vid_inventario; }

	@Override
	public String toString()
	{
		return "cat_vid_id: " + cat_vid_id + ", cat_vid_nombre: " + cat_vid_nombre
				+ ", plataforma: " + (plataforma != null ? plataforma.getCat_pla_nombre() : "N/A")
				+ ", cat_vid_inventario: " + cat_vid_inventario;
	}
}
