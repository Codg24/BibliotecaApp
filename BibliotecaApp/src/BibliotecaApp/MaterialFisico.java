package BibliotecaApp;

import java.util.ArrayList;
import java.util.List;

abstract class MaterialFisico extends Material implements Prestable{
	protected List<Ejemplar> ejemplares;
	
	public MaterialFisico(String id, String titulo, String editorial, int ano) {
		super(id, titulo, editorial, ano);
		this.ejemplares = new ArrayList<>();
	}
	
	public List<Ejemplar> getEjemplares() {
		return this.ejemplares;
	}
	// Revisa si algun ejemplar ya tiene el codigo de barra del argumento
	public boolean tieneCodigoEjemplar(String codigo) {
		if (codigo == null) {
			return false;
		}
		return this.ejemplares.stream().anyMatch(e -> e.getCodigo().equalsIgnoreCase(codigo.trim()));
	}
	
	public int totalEjemplares() {
		return this.ejemplares.size();
	}
	// Devuelve la cantidad de ejemplares que aun no estan prestados
	public int ejemplaresDisponibles() {
		int disponibles = 0;
		for(Ejemplar e: ejemplares) {
			if(e.isDisponible()) {
				disponibles++;
			}
		}
		return disponibles;
	}
	// Regresa el primer ejemplar disponible en la lista
	public Ejemplar obtenerDisponible() {
		for(Ejemplar e: ejemplares) {
			if(e.isDisponible()) {
				return e;
			}
		}
		return null;
	}
	
	// Agrega un ejemplar de un material a la lista, validando que no este vacio el codigo o que no este repetido
	public void agregarEjemplar(String codigo, String ubicacion) throws EjemplarInvalidoException {
	    if (codigo == null || codigo.trim().isEmpty()) {
	        throw new EjemplarInvalidoException("Falta el codigo del ejemplar");
	    }
	    boolean duplicado = this.ejemplares.stream().anyMatch(e -> e.getCodigo().equalsIgnoreCase(codigo));
	    if (duplicado) {
	        throw new EjemplarInvalidoException("Ya existe un ejemplar con el mismo codigo");
	    }
	    Ejemplar nuevo = new Ejemplar(codigo, ubicacion, this);
	    this.ejemplares.add(nuevo);
	}

	@Override
	public boolean esPrestable() {
		return ejemplaresDisponibles() > 0;
	}
}
