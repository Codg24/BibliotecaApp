package BibliotecaApp;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ServicioPrestamos {
	// Contadores para generar los id de préstamos, multas y reservas
	public static int idpact = 0, idmact = 0, idract = 0;
	
	private List<Prestamo> prestamos;
	private List<Reserva> reservas;
	private ServicioNotificaciones servicioNotificaciones;
	
	// Inicializa las listas y enlaza el servicio de notificaciones
	public ServicioPrestamos(ServicioNotificaciones servicioNotificaciones) {
		this.prestamos = new ArrayList<>();
		this.reservas = new ArrayList<>();
		this.servicioNotificaciones = servicioNotificaciones;
	}
	
	public List<Prestamo> getPrestamos() {
		return prestamos;
	}
	
	public List<Reserva> getReservas() {
		return reservas;
	}
	
	// Verifica si el usuario ya tiene un prestamo activo de este mismo material para evitar duplicados
	public boolean tienePrestamo(Usuario u, Material m) {
		return u.prestamosActivos().stream().anyMatch(p -> p.getMaterial() != null && p.getMaterial().getId().equals(m.getId()));
	}

	// Revisa la cola de reservas pendientes para saber si el material esta apartado para otros usuarios
	public boolean estaReservado(Usuario u, Material m) {
		// Obtiene las reservas pendientes del material en orden de llegada
		List<Reserva> cola = this.reservas.stream().filter(r -> r.getMaterial().getId().equals(m.getId()) && r.getEstado() == EstadoReserva.PENDIENTE).collect(Collectors.toList());

		if (cola.isEmpty()) {
			return false;
		}

		// Consulta cuantas unidades estan libres actualmente
		int disponibles = 0;
		if (m instanceof MaterialFisico) {
			disponibles = ((MaterialFisico) m).ejemplaresDisponibles();
		} else if (m instanceof MaterialDigital) {
			disponibles = ((MaterialDigital) m).getNumLicencias();
		}

		// Si sobran unidades cualquiera puede solicitarlo
		if (disponibles > cola.size()) {
			return false;
		}

		// Revisa si el usuario esta dentro de los primeros lugares de la cola
		int limite = Math.min(disponibles, cola.size());
		for (int i = 0; i < limite; i++) {
			if (cola.get(i).getUsuario().getId().equals(u.getId())) {
				return false;
			}
		}
		return true;
	}
	
	// Valida las restricciones y registra el prestamo de un ejemplar por 7 días
	public Prestamo procesarPrestamo(Usuario u, Ejemplar e) throws PrestamoInvalidoException {
		// Validaciones
		if (u == null || e == null || e.getMaterial() == null) {
			throw new PrestamoInvalidoException("Usuario o ejemplar invalido");
		}

		if (!u.puedeSolicitar()) {
			throw new PrestamoInvalidoException("El usuario alcanzo el limite de prestamos o tiene multas pendientes");
		}

		if (!e.isDisponible()) {
			throw new PrestamoInvalidoException("El ejemplar no esta disponible");
		}

		if (!e.getMaterial().esPrestable()) {
			throw new PrestamoInvalidoException("El material no se puede prestar");
		}

		if (tienePrestamo(u, e.getMaterial())) {
			throw new PrestamoInvalidoException("El usuario ya tiene un ejemplar de este material");
		}

		if (estaReservado(u, e.getMaterial())) {
			throw new PrestamoInvalidoException("El material esta reservado por otro usuario");
		}

		// Ocupa el ejemplar, genera el prestamo, lo vincula al usuario y cierra su reserva
		e.setDisponible(false);
		String id = String.format("P-%06d", ++idpact);
		Prestamo prestamo = new Prestamo(id, 7, u, e);
		this.prestamos.add(prestamo);
		u.agregarPrestamo(prestamo);
		completarReserva(u, e.getMaterial());
		return prestamo;
	}
	
	// Valida las restricciones y registra el prestamo de una licencia por 7 días
	public Prestamo procesarPrestamo(Usuario u, MaterialDigital md) throws PrestamoInvalidoException {
		// Validaciones
		if (u == null || md == null) {
			throw new PrestamoInvalidoException("Usuario o material digital invalido");
		}

		if (!u.puedeSolicitar()) {
			throw new PrestamoInvalidoException("El usuario alcanzo el limite de prestamos o tiene multas pendientes");
		}

		if (!md.verificarLicencia()) {
			throw new PrestamoInvalidoException("No hay licencias disponibles");
		}

		if (tienePrestamo(u, md)) {
			throw new PrestamoInvalidoException("El usuario ya tiene una licencia activa de este material");
		}

		if (estaReservado(u, md)) {
			throw new PrestamoInvalidoException("El material digital esta reservado por otro usuario");
		}

		// Descuenta una licencia, genera el prestamo, lo vincula al usuario y cierra su reserva
		md.ocuparLicencia();
		String id = String.format("P-%06d", ++idpact);
		Prestamo prestamo = new Prestamo(id, 7, u, md);
		this.prestamos.add(prestamo);
		u.agregarPrestamo(prestamo);
		completarReserva(u, md);
		return prestamo;
	}
	
	// Cierra el prestamo, lo libera, aplica multa si hubo atraso y avisa a reservas
	public void procesarDevolucion(Prestamo p) throws PrestamoInvalidoException {
		if (p == null || !p.isActivo()) {
			throw new PrestamoInvalidoException("El prestamo no existe o ya fue devuelto");
		}
		
		// Calcula los días restantes
		int diasFaltantes = p.calcularDias();
		p.registrarDevolucion(LocalDate.now());
		
		// Si los días son negativos hubo atraso, multa
		if (diasFaltantes < 0) {
			try {
				int diasRetraso = Math.abs(diasFaltantes);
				double monto = diasRetraso * 10;
				String id = String.format("M-%06d", ++idmact);
				Multa multa = new Multa(id, monto);
				p.setMulta(multa);
			} catch (MultaInvalidaException e) {
				throw new PrestamoInvalidoException("Error al generar la multa: " + e.getMessage());
			}
		}
		// Al liberarse, notifica al primer usuario en la cola
		if (p.getMaterial() != null) {
			notificarReservas(p.getMaterial());
		}
	}
	
	// Registra una reserva solo cuando el material no esta libre
	public Reserva crearReserva(Usuario u, Material m) throws ReservaInvalidaException {
		if (u == null || m == null) {
			throw new ReservaInvalidaException("Usuario o material invalido");
		}

		// No puede reservar si el usuario tiene multas, el material es de consulta o si ya lo tiene prestado
		if (u.deudaTotal() > 0) {
			throw new ReservaInvalidaException("El usuario tiene multas pendientes");
		}

		if (!m.esReservable()) {
			throw new ReservaInvalidaException("No se puede reservar este material (solo consulta)");
		}

		if (tienePrestamo(u, m)) {
			throw new ReservaInvalidaException("No puedes reservar un material que ya tienes prestado");
		}

		if (m instanceof MaterialFisico && ((MaterialFisico) m).totalEjemplares() == 0) {
			throw new ReservaInvalidaException("Este material aun no tiene ejemplares registrados");
		}

		// Verifica que no haya ejemplares ni licencias disponibles
		long reservasPendientes = this.reservas.stream().filter(r -> r.getMaterial().getId().equals(m.getId()) && r.getEstado() == EstadoReserva.PENDIENTE).count();

		if (m instanceof MaterialFisico && ((MaterialFisico) m).ejemplaresDisponibles() > reservasPendientes) {
			throw new ReservaInvalidaException("Hay ejemplares disponibles en estanteria");
		}

		if (m instanceof MaterialDigital && ((MaterialDigital) m).getNumLicencias() > reservasPendientes) {
			throw new ReservaInvalidaException("Hay licencias disponibles");
		}

		// Evita que un mismo usuario duplique su reserva
		boolean reservado = this.reservas.stream().anyMatch(r -> r.getUsuario().getId().equals(u.getId()) &&r.getMaterial().getId().equals(m.getId()) && r.getEstado() == EstadoReserva.PENDIENTE);
		if (reservado) {
			throw new ReservaInvalidaException("El usuario ya reservo este material");
		}

		// Crea la reserva en estado PENDIENTE y la añade a la cola y a la lista de reservas de usuario
		String id = String.format("R-%06d", ++idract);
		Reserva reserva = new Reserva(id, u, m);
		this.reservas.add(reserva);
		u.agregarReserva(reserva);
		return reserva;
	}
	
	// Filtra los prestamos activos cuya fecha de entrega vence hoy o en 2 días
	public List<Prestamo> proximosVencimientos() {
		return this.prestamos.stream().filter(p -> p.isActivo() && p.calcularDias() >= 0 && p.calcularDias() <= 2).collect(Collectors.toList());
	}
	
	// Busca la primera reserva y envia el aviso de disponibilidad
	public void notificarReservas(Material m) {
		if (m == null || this.servicioNotificaciones == null) {
			return;
		}
		this.reservas.stream().filter(r -> r.getMaterial().getId().equals(m.getId()) && r.getEstado() == EstadoReserva.PENDIENTE).findFirst().ifPresent(r -> this.servicioNotificaciones.notificarDisponibilidad(r));
	}
	
	// Extiende 7 dias el vencimiento si el prestamo esta vigente, sin multas, dentro del límite y sin reservas en espera
	public void renovarPrestamo(Prestamo p) throws PrestamoInvalidoException {
		if (p == null || !p.isActivo()) {
			throw new PrestamoInvalidoException("No se puede renovar el prestamo");
		}
		if (p.getUsuario().deudaTotal() > 0) {
			throw new PrestamoInvalidoException("No se puede renovar, el usuario tiene multas");
		}
		if (p.calcularDias() < 0) {
			throw new PrestamoInvalidoException("El prestamo esta vencido");
		}
		if (!p.puedeRenovarse()) {
			throw new PrestamoInvalidoException("Se alcanzo el limite de renovaciones");
		}
		
		// No puede renovar si otro usuario ya esta esperando el material en la cola
		Material mat = p.getMaterial();
		boolean reservado = mat != null && this.reservas.stream().anyMatch(r -> r.getMaterial().getId().equals(mat.getId()) && r.getEstado() == EstadoReserva.PENDIENTE);
		
		if (reservado) {
			throw new PrestamoInvalidoException("No se puede renovar, ya esta reservado");
		}
		
		p.extenderFecha(7);
	}
	
	// Recorre todos los prestamos del usuario, liquida sus multas y devuelve el monto total
	public double pagarMultas(Usuario u) throws UsuarioInvalidoException {
		if (u == null) {
			throw new UsuarioInvalidoException("Usuario invalido");
		}
		double total = 0;
		for (Prestamo p : u.getPrestamos()) {
			if (p.getMulta() != null && !p.getMulta().isPagado()) {
				total += p.getMulta().getMonto();
				p.getMulta().liquidar();
			}
		}
		return total;
	}
	
	// Cancela una reserva pendiente y avisa al siguiente
	public void cancelarReserva(Reserva r) throws ReservaInvalidaException {
		if (r == null || r.getEstado() != EstadoReserva.PENDIENTE) {
			throw new ReservaInvalidaException("La reserva no existe o no esta pendiente");
		}
		r.cancelar();
		
		// Comprueba si el material quedo libre para ceder el turno
		Material mat = r.getMaterial();
		boolean hayDisponibilidad = false;
		if (mat instanceof MaterialFisico) {
			hayDisponibilidad = ((MaterialFisico) mat).esPrestable();
		} else if (mat instanceof MaterialDigital) {
			hayDisponibilidad = ((MaterialDigital) mat).verificarLicencia();
		}
		
		if (hayDisponibilidad) {
			notificarReservas(mat);
		}
	}
	
	// Marca como COMPLETADA la reserva pendiente de un usuario cuando hace el prestamo
	public void completarReserva(Usuario u, Material m) {
		if (u == null || m == null) {
			return;
		}
		
		this.reservas.stream().filter(r -> r.getUsuario().getId().equals(u.getId()) && r.getMaterial().getId().equals(m.getId()) && r.getEstado() == EstadoReserva.PENDIENTE).findFirst().ifPresent(Reserva::completar);
	}
	
	// Obtiene la lista de prestamos que tienen una multa pendiente
	public List<Prestamo> prestamosConMultas() {
		return this.prestamos.stream().filter(p -> p.getMulta() != null && !p.getMulta().isPagado()).collect(Collectors.toList());
	}
}