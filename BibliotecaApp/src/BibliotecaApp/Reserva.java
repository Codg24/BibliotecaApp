package BibliotecaApp;

import java.time.LocalDate;

public class Reserva {
	private String id;
	private LocalDate fecha;
	private EstadoReserva estado;
	
	private Usuario usuario;
	private Material material;
	
	public Reserva(String id, Usuario usuario, Material material) {
		this.id = id;
		fecha = LocalDate.now();
		this.estado = EstadoReserva.PENDIENTE;
		this.usuario = usuario;
		this.material = material;
	}
	
	public String getId() {
		return id;
	}
	
	public LocalDate getFecha() {
		return fecha;
	}
	
	public EstadoReserva getEstado() {
		return estado;
	}
	
	public Usuario getUsuario() {
		return usuario;
	}
	
	public Material getMaterial() {
		return material;
	}
	// El estado de reserva pasa a cancelado solo si estaba pendiente
	public void cancelar() {
		if(this.estado == EstadoReserva.PENDIENTE) {
			this.estado = EstadoReserva.CANCELADA;
		}
	}
	// El estado de reserva pasa a completado solo si estaba pendiente
	public void completar() {
		if(this.estado == EstadoReserva.PENDIENTE) {
			this.estado = EstadoReserva.COMPLETADA;
		}
	}
	
	@Override
	public String toString() {
		return id + " - " + material.getTitulo() + " | Usuario: " + usuario.getNombre() 
			+ " | Fecha: " + fecha + " | Estado: " + estado;
	}
}
