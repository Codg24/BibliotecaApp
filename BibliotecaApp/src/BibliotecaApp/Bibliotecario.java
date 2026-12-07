package BibliotecaApp;

public class Bibliotecario extends Persona{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private String turno;
	
	public Bibliotecario(String nombre, String email, String password, String turno) {
		super(String.format("BT-%06d", ++contid), nombre, email, password);
		this.turno = turno;
	}
	
	public String getTurno() {
		return turno;
	}
}
