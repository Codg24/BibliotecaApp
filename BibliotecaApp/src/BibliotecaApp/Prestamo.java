package BibliotecaApp;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Prestamo {
	private String id;
	private LocalDate fechaInicio;
	private LocalDate fechaVencimiento;
	private LocalDate fechaDevolucion;
	private boolean activo;
	private int renovaciones;
	
	private Usuario usuario;
	private Ejemplar ejemplar;
	private MaterialDigital materialDigital;
	private Multa multa;
	
	public Prestamo(String id, int plazo, Usuario usuario, Ejemplar ejemplar) {
		this.id = id;
		this.fechaInicio = LocalDate.now();
		this.fechaVencimiento = LocalDate.now().plusDays(plazo);
		this.fechaDevolucion = null;
		this.activo = true;
		this.renovaciones = 0;
		this.usuario = usuario;
		this.ejemplar = ejemplar;
		this.materialDigital = null;
		this.multa = null;
	}
	
	public Prestamo(String id, int plazo, Usuario usuario, MaterialDigital materialDigital) {
		this.id = id;
		this.fechaInicio = LocalDate.now();
		this.fechaVencimiento = LocalDate.now().plusDays(plazo);
		this.fechaDevolucion = null;
		this.activo = true;
		this.renovaciones = 0;
		this.usuario = usuario;
		this.ejemplar = null;
		this.materialDigital = materialDigital;
		this.multa = null;
	}
	
	public boolean isActivo() {
		return activo;
	}
	
	public String getId() {
		return id;
	}
	
	public LocalDate getFechaInicio() {
		return fechaInicio;
	}
	
	public LocalDate getFechaVencimiento() {
		return fechaVencimiento;
	}
	
	public LocalDate getFechaDevolucion() {
		return fechaDevolucion;
	}
	
	public int getRenovaciones() {
		return renovaciones;
	}
	// Valida que el usuario no haya pasado el limite de renovaciones que es 2
	public boolean puedeRenovarse() {
		return this.activo && this.renovaciones < 2;
	}
	
	public Usuario getUsuario() {
		return usuario;
	}
	
	public Ejemplar getEjemplar() {
		return ejemplar;
	}
	
	public Multa getMulta() {
		return multa;
	}
	
	public MaterialDigital getMaterialDigital() {
		return materialDigital;
	}

	public Material getMaterial() {
		if (this.ejemplar != null) {
			return this.ejemplar.getMaterial();
		}
		return this.materialDigital;
	}
	
	public void setMulta(Multa multa) {
		this.multa = multa;
	}
	// Calcula los dias que faltan o pasaron de la fecha de vencimiento
	public int calcularDias() {
		if (!activo) {
			return 0;
		}
		return (int) ChronoUnit.DAYS.between(LocalDate.now(), this.fechaVencimiento);
	}
	// Registra la devolucion y cambia el ejemplar a ocupado
	public void registrarDevolucion(LocalDate fecha) {
		if (!this.activo) {
			return;
		}
		this.fechaDevolucion = fecha;
		this.activo = false;
		if (this.ejemplar != null) {
			this.ejemplar.setDisponible(true);
		} else if (this.materialDigital != null) {
			this.materialDigital.desocuparLicencia();
		}
	}
	// Extiende la fecha de vencimiento cierta cantidad de dias
	public void extenderFecha(int extra) {
		if (puedeRenovarse()) {
			this.fechaVencimiento = this.fechaVencimiento.plusDays(extra);
			this.renovaciones++;
		}
	}
	
	@Override
	public String toString() {
		String tituloMat = (getMaterial() != null) ? getMaterial().getTitulo() : "Desconocido";
		return id + " - " + tituloMat + " | Usuario: " + usuario.getNombre() 
			+ " | Vence: " + fechaVencimiento + " | Estado: " + (activo ? "ACTIVO" : "DEVUELTO");
	}
}