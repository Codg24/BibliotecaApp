package BibliotecaApp;

public class Revista extends MaterialFisico{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private String issn;
	private int edicion;
	private String mesPublicacion;
	
	public Revista(String titulo, String editorial, int ano, String issn, int edicion, String mes) {
		super(String.format("RT-%06d", ++contid), titulo, editorial, ano);
		this.issn = issn;
		this.edicion = edicion;
		this.mesPublicacion = mes;
	}
	
	public String getIssn() { 
		return issn; 
	}
	
	public int getEdicion() { 
		return edicion; 
	
	}
	public String getMesPublicacion() { 
		return mesPublicacion; 
	}

	@Override
	public String toString() {
		return super.toString() + " | Revista - Ed. " + edicion + " (" + mesPublicacion + ") | ISSN: " + issn
			+ " | Disponibles: " + ejemplaresDisponibles() + "/" + totalEjemplares();
	}
}
