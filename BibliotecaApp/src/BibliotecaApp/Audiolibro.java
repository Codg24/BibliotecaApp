package BibliotecaApp;

public class Audiolibro extends MaterialDigital{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private String narrador;
	private int duracionMinutos;
	private String formatoAudio;
	
	public Audiolibro(String titulo, String editorial, int ano, int tamano, String url, int licencias, String narrador, int duracion, String formato) throws MaterialDigitalInvalidoException {
		super(String.format("AL-%06d", ++contid), titulo, editorial, ano, tamano, url, licencias);
		this.narrador = narrador;
		this.duracionMinutos = duracion;
		this.formatoAudio = formato;
	}
	
	public String getNarrador() { 
		return narrador; 
	}
	
	public int getDuracionMinutos() { 
		return duracionMinutos; 
	}
	
	public String getFormatoAudio() { 
		return formatoAudio; 
	}
	//
	@Override
	public String toString() {
		return super.toString() + " | Audiolibro (" + formatoAudio + ") - Narrador: " + narrador 
			+ " | " + duracionMinutos + " min";
	}
}
