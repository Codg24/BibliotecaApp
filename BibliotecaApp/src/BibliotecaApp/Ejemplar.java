package BibliotecaApp;

public class Ejemplar {
	private String codigo;
	private String ubicacion;
	private boolean disponible;
	private MaterialFisico material;
	
	public Ejemplar(String codigo, String ubicacion, MaterialFisico material) {
		this.codigo = codigo;
		this.ubicacion = ubicacion;
		this.disponible = true;
		this.material = material;
	}
	
	public boolean isDisponible() {
		return disponible;
	}
	
	public void setDisponible(boolean d) {
		this.disponible = d;
	}
	
	public String getCodigo() { 
		return codigo; 
	}
	
	public String getUbicacion() { 
		return ubicacion; 
	}
	
	public MaterialFisico getMaterial() {
		return material;
	}

	@Override
	public String toString() {
		return "Ejemplar - " + codigo + " - " + material.getTitulo() 
			+ " | Ubicacion: " + ubicacion + " | " + (disponible ? "Disponible" : "Prestado");
	}
}
