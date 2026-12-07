package BibliotecaApp;

abstract class Material {
	protected String id;
	protected String titulo;
	protected String editorial;
	protected int anoPublicacion;
	
	public Material(String id, String titulo, String editorial, int ano) {
		this.id = id;
		this.titulo = titulo;
		this.editorial = editorial;
		this.anoPublicacion = ano;
	}
	
	public String getId() {
		return id;
	}
	
	public String getTitulo() {
		return titulo;
	}
	
	public String getEditorial() {
		return editorial;
	}

	public int getAnoPublicacion() {
		return anoPublicacion;
	}
	
	public boolean esReservable() {
		return true;
	}

	@Override
	public String toString() {
		return  id + " - " + titulo + " (" + editorial + ", " + anoPublicacion + ")";
	}
}
