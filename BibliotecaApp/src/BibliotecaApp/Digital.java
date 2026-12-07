package BibliotecaApp;

public interface Digital {
	// Metodo para generar enlace y verificar licencias disponibles para todos los materiales digitales
	public abstract String generarEnlace();
	public abstract boolean verificarLicencia();
}
