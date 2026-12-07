package BibliotecaApp;

public class Audiovisual extends MaterialFisico{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private int duracionMinutos;
	private String formato;
	private String director;
	private String clasificacion;
	
	public Audiovisual(String titulo, String editorial, int ano, int duracion, String formato, String director, String clasificacion) {
		super(String.format("AV-%06d", ++contid), titulo, editorial, ano);
		this.duracionMinutos = duracion;
		this.formato = formato;
		this.director = director;
		this.clasificacion = clasificacion;
	}
	
	public int getDuracionMinutos() { 
		return duracionMinutos; 
	}
	
	public String getFormato() { 
		return formato; 
	}
	
	public String getDirector() { 
		return director; 
	}
	
	public String getClasificacion() { 
		return clasificacion; 
	}

	@Override
	public String toString() {
		return super.toString() + " | Audiovisual (" + formato + ") - Dir: " + director 
			+ " | " + duracionMinutos + " min | Clasif: " + clasificacion
			+ " | Disponibles: " + ejemplaresDisponibles() + "/" + totalEjemplares();
	}
}
