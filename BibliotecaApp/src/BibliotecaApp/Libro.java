package BibliotecaApp;

public class Libro extends MaterialFisico {
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private String isbn;
	private String autor;
	private int numPaginas;
	private String genero;
	private boolean soloConsulta;
	
	public Libro(String titulo, String editorial, int ano, String isbn, String autor, int pags, String genero, boolean consulta) {
		super(String.format("LB-%06d", ++contid), titulo, editorial, ano);
		this.isbn = isbn;
		this.autor = autor;
		this.numPaginas = pags;
		this.genero = genero;
		this.soloConsulta = consulta;
	}
	
	public String getIsbn() { 
		return isbn; 
	}
	
	public String getAutor() { 
		return autor; 
	}
	
	public int getNumPaginas() { 
		return numPaginas; 
	}
	
	public String getGenero() { 
		return genero; 
	
	}
	
	public boolean isSoloConsulta() { 
		return soloConsulta; 
	}

	@Override
	public String toString() {
		return super.toString() + " | Libro - Autor: " + autor + " | ISBN: " + isbn 
			+ (soloConsulta ? " Solo consulta" : "") 
			+ " | Disponibles: " + ejemplaresDisponibles() + "/" + totalEjemplares();
	}
	// Es reservable cuando no es de consulta
	@Override
	public boolean esReservable() {
		return !this.soloConsulta;
	}
	// Es prestable cuando no es de consulta y hay ejemplares
	@Override
	public boolean esPrestable() {
		return !this.soloConsulta && super.esPrestable();
	}
}
