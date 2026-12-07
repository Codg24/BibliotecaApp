package BibliotecaApp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

// Clase que administra el catalogo, los usuarios y conecta los servicios
public class GestorBiblioteca {
	private List<Material> catalogo;
	private List<Persona> usuarios;
	
	private ServicioPrestamos servicioPrestamos;
	private ServicioAutentificacion servicioAutentificacion;
	private ServicioNotificaciones servicioNotificaciones;
	
	// Inicializa las listas vacias y crea los servicios
	public GestorBiblioteca(){
		this.catalogo = new ArrayList<>();
		this.usuarios = new ArrayList<>();
		this.servicioNotificaciones = new ServicioNotificaciones();
		this.servicioPrestamos = new ServicioPrestamos(this.servicioNotificaciones);
		this.servicioAutentificacion = new ServicioAutentificacion(this.usuarios);
	}
	
	public List<Material> getCatalogo() {
		return catalogo;
	}

	public List<Persona> getUsuarios() {
		return usuarios;
	}

	public ServicioPrestamos getServicioPrestamos() {
		return servicioPrestamos;
	}

	public ServicioAutentificacion getServicioAutentificacion() {
		return servicioAutentificacion;
	}

	public ServicioNotificaciones getServicioNotificaciones() {
		return servicioNotificaciones;
	}

	// Revisa si el bibliotecario existe y esta registrado en la lista de usuarios
	public boolean esBibliotecario(Bibliotecario b) {
		if (b == null) {
			return false;
		}
		return this.usuarios.stream().anyMatch(u -> u instanceof Bibliotecario && u.getId().equals(b.getId()));
	}

	// Valida que los datos no esten vacios y que el correo no este repetido antes de guardar
	public void registrarPersona(Persona p) throws UsuarioInvalidoException {
		if (p == null) {
			throw new UsuarioInvalidoException("La persona no puede ser nula");
		}
		if (p.getNombre() == null || p.getNombre().trim().isEmpty()) {
			throw new UsuarioInvalidoException("El nombre es obligatorio");
		}
		if (p.getEmail() == null || p.getEmail().trim().isEmpty()) {
			throw new UsuarioInvalidoException("El correo electronico es obligatorio");
		}
		if (!p.passwordValido()) {
			throw new UsuarioInvalidoException("La contraseña no puede estar vacia");
		}
		boolean emailExiste = this.usuarios.stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(p.getEmail().trim()));
		if (emailExiste) {
			throw new UsuarioInvalidoException("El correo " + p.getEmail() + " ya esta registrado");
		}
		this.usuarios.add(p);
	}
	
	// Busca un material que tenga el ID buscado
	public Material buscarPorId(String id) {
		if (id == null || id.trim().isEmpty()) {
			return null;
		}
		return this.catalogo.stream().filter(m -> m.getId().equalsIgnoreCase(id.trim())).findFirst().orElse(null);
	}

	// Busca materiales que coincida con el titulo buscado
	public List<Material> buscarMaterial(String titulo){
		if(titulo == null || titulo.trim().isEmpty()) {
			return new ArrayList<>();
		}
		String buscar = titulo.toLowerCase();
		return this.catalogo.stream().filter(m -> m.getTitulo().toLowerCase().contains(buscar)).collect(Collectors.toList());
	}

	// Segun el tipo de material busca coincidencia en autor, director o narrador
	public List<Material> buscarPorAutorODirector(String nombre) {
		if (nombre == null || nombre.trim().isEmpty()) {
			return new ArrayList<>();
		}
		String buscar = nombre.toLowerCase();
		return this.catalogo.stream().filter(m -> {
			if (m instanceof Libro) {
				return ((Libro) m).getAutor().toLowerCase().contains(buscar);
			} else if (m instanceof Audiovisual) {
				return ((Audiovisual) m).getDirector().toLowerCase().contains(buscar);
			} else if (m instanceof Audiolibro) {
				return ((Audiolibro) m).getNarrador().toLowerCase().contains(buscar);
			}
			return false;}).collect(Collectors.toList());
	}

	// Devuelve una lista de los materiales que pertenecen a la clase pedida
	public List<Material> filtrarPorTipo(Class<? extends Material> tipo) {
		if (tipo == null) {
			return new ArrayList<>();
		}
		return this.catalogo.stream().filter(tipo::isInstance).collect(Collectors.toList());
	}
	
	// Verifica permisos de bibliotecario, revisa que el ID no exista y agrega el material
	public void registrarMaterial(Bibliotecario b, Material m) throws BibliotecaException {
		if (!esBibliotecario(b)) {
			throw new BibliotecaException("Acceso denegado");
		}
		if (m == null) {
			throw new BibliotecaException("El material no puede ser nulo");
		}
		boolean existeId = this.catalogo.stream().anyMatch(mat -> mat.getId().equals(m.getId()));
		if (existeId) {
			throw new BibliotecaException("Ya existe un material registrado con el mismo ID");
		}
		this.catalogo.add(m);
	}

	// Valida permisos y que el codigo no este repetido en todo el catalogo antes de crear un ejemplar
	public void agregarEjemplar(Bibliotecario b, String id, String codigo, String ubicacion) throws BibliotecaException {
		if (!esBibliotecario(b)) {
			throw new BibliotecaException("Acceso denegado");
		}
		if (codigo == null || codigo.trim().isEmpty()) {
			throw new EjemplarInvalidoException("Falta el codigo del ejemplar");
		}
		boolean duplicado = this.catalogo.stream().filter(mat -> mat instanceof MaterialFisico).map(mat -> (MaterialFisico) mat).anyMatch(mf -> mf.tieneCodigoEjemplar(codigo));
		if (duplicado) {
			throw new EjemplarInvalidoException("Ya existe un ejemplar registrado con el mismo codigo");
		}
		Material m = buscarPorId(id);
		if (m == null) {
			throw new BibliotecaException("No se encontro el material con el mismo ID");
		}
		if (!(m instanceof MaterialFisico)) {
			throw new BibliotecaException("El material seleccionado es digital");
		}
		// Agrega la copia fisica y avisa si habia alguien esperandolo
		((MaterialFisico) m).agregarEjemplar(codigo.trim(), ubicacion);
		this.servicioPrestamos.notificarReservas(m);
	}
	
	// Verifica permisos y revisa que el material no tenga prestamos activos ni reservas antes de borrarlo
	public void darDeBaja(Bibliotecario b, String id) throws BibliotecaException {
		if (!esBibliotecario(b)) {
			throw new BibliotecaException("Acceso denegado");
		}
		if (id == null || id.trim().isEmpty()) {
			throw new BibliotecaException("ID de material invalido");
		}
		String idLimpio = id.trim();

		boolean tienePrestamos = this.servicioPrestamos.getPrestamos().stream().anyMatch(p -> p.isActivo() && p.getMaterial() != null && p.getMaterial().getId().equalsIgnoreCase(idLimpio));
		boolean tieneReservas = this.servicioPrestamos.getReservas().stream().anyMatch(r -> r.getEstado() == EstadoReserva.PENDIENTE && r.getMaterial().getId().equalsIgnoreCase(idLimpio));

		if (tienePrestamos || tieneReservas) {
			throw new BibliotecaException("El material tiene prestamos activos o reservas pendientes");
		}

		boolean eliminado = this.catalogo.removeIf(m -> m.getId().equalsIgnoreCase(idLimpio));
		if (!eliminado) {
			throw new BibliotecaException("No se encontro el material con el mismo ID");
		}
	}
}