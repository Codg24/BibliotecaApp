package BibliotecaApp;

abstract class Persona {
	protected String id;
	protected String nombre;
	protected String email;
	protected String password;
	
	public Persona(String id, String nombre, String email, String password) {
		this.id = id;
		this.nombre = nombre;
		this.email = email;
		this.password = password;
	}
	
	public String getId() {
		return id;
	}
	
	public String getNombre() {
		return nombre;
	}
	
	public String getEmail() {
		return email;
	}
	// Valida que la contraseña pasada coincida con la del usuario
	public boolean login(String password) {
		return this.password != null && this.password.equals(password);
	}
	// Valida que la contraseña propuesta sea valida
	public boolean passwordValido() {
		return this.password != null && !this.password.trim().isEmpty();
	}
}
