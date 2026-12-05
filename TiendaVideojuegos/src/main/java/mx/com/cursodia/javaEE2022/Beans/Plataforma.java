package mx.com.cursodia.javaEE2022.Beans;

/**
 * Catalogo de plataformas (Nintendo Switch, PS5, Xbox, etc.)
 * Mapea la tabla cat_plataformas.
 *
 * La persistencia vive en PlataformaRepositorio / PlataformaServicio.
 */
public class Plataforma
{
	private int cat_pla_id;
	private String cat_pla_nombre;
	private String cat_pla_compania;

	public Plataforma() {}

	public Plataforma(String cat_pla_nombre, String cat_pla_compania)
	{
		this.cat_pla_nombre = cat_pla_nombre;
		this.cat_pla_compania = cat_pla_compania;
	}

	public int getCat_pla_id() { return cat_pla_id; }
	public void setCat_pla_id(int cat_pla_id) { this.cat_pla_id = cat_pla_id; }

	public String getCat_pla_nombre() { return cat_pla_nombre; }
	public void setCat_pla_nombre(String cat_pla_nombre) { this.cat_pla_nombre = cat_pla_nombre; }

	public String getCat_pla_compania() { return cat_pla_compania; }
	public void setCat_pla_compania(String cat_pla_compania) { this.cat_pla_compania = cat_pla_compania; }

	@Override
	public String toString()
	{
		return "cat_pla_id: " + cat_pla_id + ", cat_pla_nombre: " + cat_pla_nombre + ", cat_pla_compania: " + cat_pla_compania;
	}
}
