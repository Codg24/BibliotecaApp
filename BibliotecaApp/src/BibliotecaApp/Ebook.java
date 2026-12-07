package BibliotecaApp;

public class Ebook extends MaterialDigital{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private String formato;
	
	public Ebook(String titulo, String editorial, int ano, int tamano, String url, int licencias, String formato) throws MaterialDigitalInvalidoException {
		super(String.format("EB-%06d", ++contid), titulo, editorial, ano, tamano, url, licencias);
		this.formato = formato;
	}
	
	public String getFormato() { 
		return formato; 
	}

	@Override
	public String toString() {
		return super.toString() + " | Ebook (" + formato + ")";
	}
}
