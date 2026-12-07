package BibliotecaApp;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Usuario extends Persona{
	// Contador para asignar ids segun se vayan creando
	private static int contid = 0;
	
	private int limitePrestamos;
	private List<Prestamo> prestamos;
	private List<Reserva> reservas;
	
	//Valida el limite de prestamos que debe ser al menos 1
	public Usuario(String nombre, String email, String password, int limite) throws UsuarioInvalidoException {
		super(String.format("US-%06d", ++contid), nombre, email, password);
		if (limite <= 0) {
			throw new UsuarioInvalidoException("El limite de prestamos debe ser minimo 1");
		}
		this.limitePrestamos = limite;
		this.prestamos = new ArrayList<>();
		this.reservas = new ArrayList<>();
	}
	
	public int getLimitePrestamos() {
		return limitePrestamos;
	}
	
	public List<Prestamo> getPrestamos(){
		return prestamos;
	}
	
	public List<Reserva> getReservas(){
		return reservas;
	}
	// Revisa si el usuario no ha pasado del limite y no tiene deudas
	public boolean puedeSolicitar() {
		return prestamosActivos().size() < this.limitePrestamos && deudaTotal() == 0.0;
	}
	// Devuelve una lista de prestamos activos del usuario
	public List<Prestamo> prestamosActivos() {
	    return prestamos.stream().filter(Prestamo::isActivo).collect(Collectors.toList());
	}
	// Calcula la deuda total del usuario
	public double deudaTotal() {
	    return prestamos.stream().filter(p -> p.getMulta() != null && !p.getMulta().isPagado()).mapToDouble(p -> p.getMulta().getMonto()).sum();
	}
	
	public void agregarPrestamo(Prestamo prestamo) {
		if(prestamo != null) {
			this.prestamos.add(prestamo);
		}
	}
	
	public void agregarReserva(Reserva reserva) {
		if(reserva != null) {
			this.reservas.add(reserva);
		}
	}
}
