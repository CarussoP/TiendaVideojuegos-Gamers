package mx.com.cursodia.javaEE2022.Beans;

/**
 * Relacion N:M "que plataformas maneja cada proveedor".
 * Mapea la tabla proveedores_plataformas. Es la pieza clave de la regla de
 * decision: antes de asignarle una oferta a un proveedor, se valida que
 * exista un renglon aqui para su plataforma.
 *
 * La persistencia vive en ProveedorPlataformaRepositorio / AsignacionServicio.
 */
public class ProveedorPlataforma
{
	private int pp_id;
	private Proveedor proveedor;
	private Plataforma plataforma;

	public ProveedorPlataforma() {}

	public ProveedorPlataforma(Proveedor proveedor, Plataforma plataforma)
	{
		this.proveedor = proveedor;
		this.plataforma = plataforma;
	}

	public int getPp_id() { return pp_id; }
	public void setPp_id(int pp_id) { this.pp_id = pp_id; }

	public Proveedor getProveedor() { return proveedor; }
	public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }

	public Plataforma getPlataforma() { return plataforma; }
	public void setPlataforma(Plataforma plataforma) { this.plataforma = plataforma; }

	@Override
	public String toString()
	{
		return "pp_id: " + pp_id
				+ ", proveedor: " + (proveedor != null ? proveedor.getCat_prov_nombre() : "N/A")
				+ ", plataforma: " + (plataforma != null ? plataforma.getCat_pla_nombre() : "N/A");
	}
}
