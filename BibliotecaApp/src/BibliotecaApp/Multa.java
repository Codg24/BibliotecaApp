package BibliotecaApp;

import java.time.LocalDate;

public class Multa {
	private String id;
	private double monto;
	private LocalDate fecha;
	private boolean pagado;
	
	public Multa(String id, double monto) throws MultaInvalidaException {
		if (monto <= 0) {
			throw new MultaInvalidaException("El monto de la multa debe ser mayor a 0");
		}
		this.id = id;
		this.monto = monto;
		this.fecha = LocalDate.now();
		this.pagado = false;
	}
	
	public String getId() {
		return id;
	}
	
	public double getMonto() {
		return monto;
	}
	
	public LocalDate getFecha() {
		return fecha;
	}
	
	public boolean isPagado() {
		return pagado;
	}
	
	public void liquidar() {
		this.pagado = true;
	}
}
