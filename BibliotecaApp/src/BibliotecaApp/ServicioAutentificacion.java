package BibliotecaApp;

import java.util.List;

public class ServicioAutentificacion {
	private List<Persona> usuarios;
	
	public ServicioAutentificacion(List<Persona> usuarios) {
		this.usuarios = usuarios;
	}
	// Devuelve el usuario que coincide con el correo y la contraseña
	public Persona autentificarUsuario(String user, String pwd) {
		if (user == null || pwd == null || this.usuarios == null) {
			return null;
		}
		return this.usuarios.stream().filter(p -> (p.getEmail().equalsIgnoreCase(user) || p.getId().equalsIgnoreCase(user)) && p.login(pwd)).findFirst().orElse(null);
	}
}