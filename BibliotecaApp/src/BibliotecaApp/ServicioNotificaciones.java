package BibliotecaApp;

import java.util.List;

public class ServicioNotificaciones {
	// Revisa una lista de prestamos e imprime avisos si alguno ya vencio o vence pronto
	public boolean verificarVencimiento(List<Prestamo> prestamos) {
		if (prestamos == null || prestamos.isEmpty()) {
			return false;
		}
		
		boolean huboAvisos = false;
		for (Prestamo p : prestamos) {
			if (!p.isActivo()) {
				continue;
			}
			
			int diasFaltantes = p.calcularDias();
			String nombre = p.getUsuario().getNombre();
			
			if (diasFaltantes < 0) {
				System.out.println("AVISO DE VENCIMIENTO: Buen dia " + nombre + ", el Prestamo: " + p.getId() + " vencio hace " + Math.abs(diasFaltantes) + " dias");
				huboAvisos = true;
			} else if (diasFaltantes <= 2) {
				System.out.println("RECORDATORIO DE VENCIMIENTO: Buen dia " + nombre + ", el prestamo: " + p.getId() + " vence en " + diasFaltantes + " dias, exactamente el " + p.getFechaVencimiento());
				huboAvisos = true;
			}
		}
		// Devuelve true si se mostro algun aviso
		return huboAvisos;
	}
	// Notifica al usuario que estaba esperando en reserva que el material ya esta disponible
	public void notificarDisponibilidad(Reserva r) {
		if(r == null || r.getEstado() != EstadoReserva.PENDIENTE) {
			return;
		}
		System.out.println("RESERVA DISPONIBLE: Buen dia " + r.getUsuario().getNombre() + ", el material " + r.getMaterial().getTitulo() + " ya esta disponible. ID reserva: " + r.getId());
	}
}
