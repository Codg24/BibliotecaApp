package BibliotecaApp;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
	// Crea el gestor de la biblioteca y el scanner
	private static GestorBiblioteca gestor = new GestorBiblioteca();
	private static Scanner sc = new Scanner(System.in);
	
	// Carga datos iniciales y mantiene el menu activo hasta salir
	public static void main(String[] args) {
		cargarDatosPrueba();

		boolean salir = false;
		while (!salir) {
			System.out.println("\n---BIBLIOTECA---");
			System.out.println("1. Iniciar sesion");
			System.out.println("2. Registrarse");
			System.out.println("3. Ver catalogo");
			System.out.println("0. Salir");
			System.out.print("Selecciona una opcion: ");

			int op = leer();
			switch (op) {
				case 1: 
					iniciarSesion();
					break;
				case 2: 
					registrarNuevoUsuario();
					break;
				case 3: 
					mostrarCatalogo();
					break;
				case 0: 
					salir = true;
					System.out.println("Saliendo");
					break;
				default:
					System.out.println("Opcion invalida");
			}
		}
		sc.close();
	}

	// Pide credenciales, valida si existen y manda a un menu dependiendo si es usuario o bibliotecario
	private static void iniciarSesion() {
		System.out.print("Correo o ID de usuario: ");
		String user = sc.nextLine().trim();
		System.out.print("Contraseña: ");
		String pwd = sc.nextLine().trim();

		Persona p = gestor.getServicioAutentificacion().autentificarUsuario(user, pwd);
		if (p == null) {
			System.out.println("Credenciales incorrectas");
			return;
		}

		System.out.println("\nBienvenid@ " + p.getNombre());
		// Si es usuario normal revisa vencimientos antes de abrir su menu
		if (p instanceof Usuario) {
			Usuario u = (Usuario) p;
			gestor.getServicioNotificaciones().verificarVencimiento(u.prestamosActivos());
			menuUsuario(u);
		} else if (p instanceof Bibliotecario) {
			menuBibliotecario((Bibliotecario) p);
		}
	}

	// Pide datos basicos, crea un usuario nuevo con limite de 3 prestamos y lo guarda
	private static void registrarNuevoUsuario() {
		try {
			System.out.print("Nombre: ");
			String nombre = sc.nextLine().trim();
			System.out.print("Correo electronico: ");
			String email = sc.nextLine().trim();
			System.out.print("Contraseña: ");
			String pwd = sc.nextLine().trim();

			Usuario nuevo = new Usuario(nombre, email, pwd, 3);
			gestor.registrarPersona(nuevo);
			System.out.println("Usuario registrado con exito, tu ID es: " + nuevo.getId());
		} catch (BibliotecaException e) {
			System.out.println("Error al registrar: " + e.getMessage());
		}
	}

	// Muestra el menu de usuario usuario hasta salir
	private static void menuUsuario(Usuario u) {
		boolean cerrarSesion = false;
		while (!cerrarSesion) {
			System.out.println("\n---MENU USUARIO---");
			System.out.println("1. Buscar material por Titulo o Autor/Director");
			System.out.println("2. Buscar catalogo por tipo");
			System.out.println("3. Solicitar prestamo");
			System.out.println("4. Devolver material");
			System.out.println("5. Renovar prestamo");
			System.out.println("6. Reservar material");
			System.out.println("7. Cancelar una reserva");
			System.out.println("8. Ver mis prestamos y reservas");
			System.out.println("9. Consultar y pagar multas (Deuda total: $" + u.deudaTotal() + ")");
			System.out.println("0. Cerrar sesion");
			System.out.print("Opcion: ");

			int op = leer();
			switch (op) {
				case 1:
					buscarEnCatalogo();
					break;
				case 2:
					filtrarCatalogoPorTipo();
					break;
				case 3:
					solicitarPrestamo(u);
					break;
				case 4:
					devolverPrestamo(u);
					break;
				case 5: 
					renovarPrestamo(u);
					break;
				case 6: 
					reservarMaterial(u);
					break;
				case 7:
					cancelarReservaUsuario(u);
					break;
				case 8: 
					verActividadUsuario(u);
					break;
				case 9: 
					gestionarMultas(u);
					break;
				case 0: 
					cerrarSesion = true;
					break;
				default:
					System.out.println("Opcion invalida");
					break;
			}
		}
	}

	// Muestra el menu del bibliotecario hasta salir
	private static void menuBibliotecario(Bibliotecario b) {
		boolean cerrarSesion = false;
		while (!cerrarSesion) {
			System.out.println("\n---MENU BIBLIOTECARIO---");
			System.out.println("1. Ver catalogo");
			System.out.println("2. Registrar nuevo material");
			System.out.println("3. Agregar ejemplar fisico a material existente");
			System.out.println("4. Dar de baja material");
			System.out.println("5. Ver vencimientos");
			System.out.println("6. Ver multas pendientes");
			System.out.println("0. Cerrar sesion");
			System.out.print("Opcion: ");

			int op = leer();
			switch (op) {
				case 1:
					mostrarCatalogo();
					break;
				case 2: 
					registrarMaterialMenu(b);
					break;
				case 3:
					altaEjemplar(b);
					break;
				case 4:
					bajaMaterial(b);
					break;
				case 5:
					if (!gestor.getServicioNotificaciones().verificarVencimiento(gestor.getServicioPrestamos().getPrestamos())) {
						System.out.println("No hay prestamos vencidos ni proximos a vencer");
					}
					break;
				case 6:
					verMultas();
					break;
				case 0:
					cerrarSesion = true;
					break;
				default:
					System.out.println("Opcion invalida");
					break;
			}
		}
	}

	// Segun la opcion elegida, selecciona la clase de material y muestra solo los de ese tipo
	private static void filtrarCatalogoPorTipo() {
		System.out.println("\n---FILTRAR POR TIPO---");
		System.out.println("1. Libros");
		System.out.println("2. Revistas");
		System.out.println("3. Audiovisuales");
		System.out.println("4. Ebooks");
		System.out.println("5. Audiolibros");
		System.out.print("Selecciona el tipo: ");

		int op = leer();
		Class<? extends Material> clase = null;
		switch (op) {
			case 1: 
				clase = Libro.class; 
				break;
			case 2: 
				clase = Revista.class; 
				break;
			case 3: 
				clase = Audiovisual.class; 
				break;
			case 4: 
				clase = Ebook.class; 
				break;
			case 5: 
				clase = Audiolibro.class; 
				break;
			default:
				System.out.println("Opcion invalida");
				return;
		}

		List<Material> filtrados = gestor.filtrarPorTipo(clase);
		if (filtrados.isEmpty()) {
			System.out.println("No hay materiales de ese tipo");
			return;
		}
		System.out.println("\n---RESULTADOS---");
		filtrados.forEach(System.out::println);
	}

	// Manda al menu de registro segun el tipo de material elegido
	private static void registrarMaterialMenu(Bibliotecario b) {
		System.out.println("\n---REGISTRAR---");
		System.out.println("1. Libro");
		System.out.println("2. Revista");
		System.out.println("3. Audiovisual");
		System.out.println("4. Ebook");
		System.out.println("5. Audiolibro");
		System.out.println("0. Cancelar");
		System.out.print("Opcion: ");

		int tipo = leer();
		switch (tipo) {
			case 1:
				altaLibro(b);
				break;
			case 2: 
				altaRevista(b);
				break;
			case 3:
				altaAudiovisual(b);
				break;
			case 4:
				altaEbook(b);
				break;
			case 5:
				altaAudiolibro(b);
				break;
			case 0:
				System.out.println("Cancelando");
				break;
			default:
				System.out.println("Opcion no valida");
				break;
		}
	}

	// Obtiene todos los materiales registrados y los imprime
	private static void mostrarCatalogo() {
		List<Material> lista = gestor.getCatalogo();
		if (lista.isEmpty()) {
			System.out.println("El catalogo esta vacio");
			return;
		}
		System.out.println("\n---CATALOGO---");
		lista.forEach(System.out::println);
	}

	// Busca coincidencias del catalogo ya sea por titulo o como por autor, director o narrador
	private static void buscarEnCatalogo() {
		System.out.print("Escriba Titulo o Autor/Director: ");
		String q = sc.nextLine().trim();
		List<Material> porTitulo = gestor.buscarMaterial(q);
		List<Material> porAutor = gestor.buscarPorAutorODirector(q);

		if (porTitulo.isEmpty() && porAutor.isEmpty()) {
			System.out.println("No se encontro algo relacionado");
			return;
		}
		if (!porTitulo.isEmpty()) {
			System.out.println("Resultados por titulo:");
			porTitulo.forEach(System.out::println);
		}
		if (!porAutor.isEmpty()) {
			System.out.println("Resultados por autor/director/narrador:");
			porAutor.forEach(System.out::println);
		}
	}

	// Busca el material por ID y hace el prestamo dependiendo si es fisico o digital
	private static void solicitarPrestamo(Usuario u) {
		mostrarCatalogo();
		System.out.print("\nIngrese el ID del material a solicitar: ");
		String id = sc.nextLine().trim();
		Material m = gestor.buscarPorId(id);

		if (m == null) {
			System.out.println("Material no encontrado");
			return;
		}

		try {
			Prestamo p;
			String enlace = null;

			// Si es fisico verifica que no sea solo consulta, tenga copias y toma una libre y si no hay ofrece una reserva
			if (m instanceof MaterialFisico) {
				MaterialFisico mf = (MaterialFisico) m;
				if (mf instanceof Libro && ((Libro) mf).isSoloConsulta()) {
					System.out.println("Este libro es de solo consulta");
					return;
				}
				if (mf.totalEjemplares() == 0) {
					System.out.println("Este material aun no tiene ejemplares");
					return;
				}
				Ejemplar ej = mf.obtenerDisponible();
				if (ej == null) {
					ofrecerReserva(u, m, "No hay ejemplares disponibles");
					return;
				}
				p = gestor.getServicioPrestamos().procesarPrestamo(u, ej);
			// Si es digital, revisa que haya licencias libres y da el enlace, si no ofrece reserva
			} else if (m instanceof MaterialDigital) {
				MaterialDigital md = (MaterialDigital) m;
				if (!md.verificarLicencia()) {
					ofrecerReserva(u, m, "No hay licencias disponibles");
					return;
				}
				enlace = md.generarEnlace();
				p = gestor.getServicioPrestamos().procesarPrestamo(u, md);
			} else {
				System.out.println("Tipo de material desconocido");
				return;
			}
			System.out.println("Prestamo aprobado");
			if (enlace != null) {
				System.out.println("URL: " + enlace);
			}
		} catch (PrestamoInvalidoException e) {
			System.out.println("No se pudo realizar el prestamo: " + e.getMessage());
		}
	}

	// Verifica si el material admite reservas y si el usuario acepta la reserva
	private static void ofrecerReserva(Usuario u, Material m, String motivo) {
		System.out.println(motivo);
		if (!m.esReservable()) {
			System.out.println("Este material no se puede reservar");
			return;
		}
		System.out.print("Deseas hacer reserva? (S/N): ");
		if (sc.nextLine().trim().equalsIgnoreCase("S")) {
			try {
				Reserva r = gestor.getServicioPrestamos().crearReserva(u, m);
				System.out.println("Reserva creada con ID: " + r.getId());
			} catch (ReservaInvalidaException e) {
				System.out.println("No se pudo reservar: " + e.getMessage());
			}
		}
	}

	// Muestra prestamos activos, busca el elegido por ID, registra la devolucion y avisa si hay multa
	private static void devolverPrestamo(Usuario u) {
		List<Prestamo> activos = u.prestamosActivos();
		if (activos.isEmpty()) {
			System.out.println("No tienes prestamos activos");
			return;
		}
		activos.forEach(System.out::println);
		System.out.print("Ingrese el ID del prestamo a devolver: ");
		String id = sc.nextLine().trim();

		Prestamo target = activos.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
		try {
			gestor.getServicioPrestamos().procesarDevolucion(target);
			System.out.println("Devolucion hecha");
			if (target != null && target.getMulta() != null) {
				System.out.println("Multa generada por atraso de $" + target.getMulta().getMonto());
			}
		} catch (PrestamoInvalidoException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Busca el prestamo elegido y extiende su fecha de vencimiento
	private static void renovarPrestamo(Usuario u) {
		List<Prestamo> activos = u.prestamosActivos();
		if (activos.isEmpty()) {
			System.out.println("No tienes prestamos activos");
			return;
		}
		activos.forEach(System.out::println);
		System.out.print("Ingrese el ID del prestamo a renovar: ");
		String id = sc.nextLine().trim();

		Prestamo target = activos.stream().filter(p -> p.getId().equalsIgnoreCase(id)).findFirst().orElse(null);
		try {
			gestor.getServicioPrestamos().renovarPrestamo(target);
			System.out.println("Prestamo renovado. Nueva fecha de vencimiento: " + target.getFechaVencimiento());
		} catch (PrestamoInvalidoException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Muestra el catalogo, busca el material por ID y registra una reserva para el usuario
	private static void reservarMaterial(Usuario u) {
		mostrarCatalogo();
		System.out.print("Ingrese el ID del material a reservar: ");
		String id = sc.nextLine().trim();
		Material m = gestor.buscarPorId(id);

		try {
			Reserva r = gestor.getServicioPrestamos().crearReserva(u, m);
			System.out.println("Reserva creada con ID: " + r.getId());
		} catch (ReservaInvalidaException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Filtra solo las reservas pendientes del usuario, busca la elegida y la cancela
	private static void cancelarReservaUsuario(Usuario u) {
		List<Reserva> pendientes = u.getReservas().stream().filter(r -> r.getEstado() == EstadoReserva.PENDIENTE).collect(Collectors.toList());

		if (pendientes.isEmpty()) {
			System.out.println("No tienes reservas pendientes por cancelar");
			return;
		}

		System.out.println("\n---RESERVAS---");
		pendientes.forEach(System.out::println);
		System.out.print("Ingrese el ID de la reserva a cancelar: ");
		String id = sc.nextLine().trim();

		Reserva target = pendientes.stream().filter(r -> r.getId().equalsIgnoreCase(id)).findFirst().orElse(null);

		try {
			gestor.getServicioPrestamos().cancelarReserva(target);
			System.out.println("Reserva cancelada");
		} catch (ReservaInvalidaException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Imprime todos los prestamos y reservas del usuario
	private static void verActividadUsuario(Usuario u) {
		System.out.println("\n---PRESTAMOS---");
		if (u.getPrestamos().isEmpty()) System.out.println("Sin registros");
		u.getPrestamos().forEach(System.out::println);
		System.out.println("\n---RESERVAS---");
		if (u.getReservas().isEmpty()) System.out.println("Sin registros");
		u.getReservas().forEach(System.out::println);
	}

	// Revisa si hay deuda, muestra las multas sin pagar y las liquida todas si el usuario quiere
	private static void gestionarMultas(Usuario u) {
		double deuda = u.deudaTotal();
		if (deuda == 0) {
			System.out.println("No tienes multas pendientes");
			return;
		}
		System.out.println("Multas pendientes:");
		for (Prestamo p : u.getPrestamos()) {
			if (p.getMulta() != null && !p.getMulta().isPagado()) {
				Multa m = p.getMulta();
				System.out.println("Multa " + m.getId() + " por $" + m.getMonto() + " | Prestamo: " + p.getId() + " (" + m.getFecha() + ")");
			}
		}
		System.out.print("Deseas liquidar tu deuda? (S/N): ");
		if (sc.nextLine().trim().equalsIgnoreCase("S")) {
			try {
				double pagado = gestor.getServicioPrestamos().pagarMultas(u);
				System.out.println("Pago realizado por $" + pagado + ". Ya no tienes deudas.");
			} catch (UsuarioInvalidoException e) {
				System.out.println("Error: " + e.getMessage());
			}
		}
	}

	// Pide los datos del libro y lo registra
	private static void altaLibro(Bibliotecario b) {
		try {
			System.out.print("Titulo: "); String titulo = sc.nextLine();
			System.out.print("Editorial: "); String ed = sc.nextLine();
			System.out.print("Año publicacion: "); int ano = leer();
			System.out.print("ISBN: "); String isbn = sc.nextLine();
			System.out.print("Autor: "); String autor = sc.nextLine();
			System.out.print("Paginas: "); int pags = leer();
			System.out.print("Genero: "); String gen = sc.nextLine();
			System.out.print("Es solo consulta? (S/N): ");
			String resp = sc.nextLine().trim();
			boolean soloConsulta = resp.equalsIgnoreCase("S") || resp.equalsIgnoreCase("SI") || resp.equalsIgnoreCase("TRUE");

			Libro libro = new Libro(titulo, ed, ano, isbn, autor, pags, gen, soloConsulta);
			gestor.registrarMaterial(b, libro);
			System.out.println("Libro registrado");
		} catch (Exception e) {
			System.out.println("Error al registrar libro: " + e.getMessage());
		}
	}
	
	// Pide los datos de la revista y la registra
	private static void altaRevista(Bibliotecario b) {
		try {
			System.out.print("Titulo: "); String titulo = sc.nextLine();
			System.out.print("Editorial: "); String ed = sc.nextLine();
			System.out.print("Año publicacion: "); int ano = leer();
			System.out.print("ISSN: "); String issn = sc.nextLine();
			System.out.print("Numero de edicion: "); int edicion = leer();
			System.out.print("Mes de publicacion: "); String mes = sc.nextLine();

			Revista revista = new Revista(titulo, ed, ano, issn, edicion, mes);
			gestor.registrarMaterial(b, revista);
			System.out.println("Revista registrada");
		} catch (Exception e) {
			System.out.println("Error al registrar revista: " + e.getMessage());
		}
	}

	// Pide los datos del material audiovisual y lo registra
	private static void altaAudiovisual(Bibliotecario b) {
		try {
			System.out.print("Titulo: "); String titulo = sc.nextLine();
			System.out.print("Editorial o Productora: "); String ed = sc.nextLine();
			System.out.print("Año publicacion: "); int ano = leer();
			System.out.print("Duracion (minutos): "); int duracion = leer();
			System.out.print("Formato (DVD/Blu-ray/CD): "); String formato = sc.nextLine();
			System.out.print("Director: "); String director = sc.nextLine();
			System.out.print("Clasificacion: "); String clasif = sc.nextLine();

			Audiovisual av = new Audiovisual(titulo, ed, ano, duracion, formato, director, clasif);
			gestor.registrarMaterial(b, av);
			System.out.println("Audiovisual registrado");
		} catch (Exception e) {
			System.out.println("Error al registrar audiovisual: " + e.getMessage());
		}
	}

	// Pide los datos del audiolibro y lo registra
	private static void altaAudiolibro(Bibliotecario b) {
		try {
			System.out.print("Titulo: "); String titulo = sc.nextLine();
			System.out.print("Editorial: "); String ed = sc.nextLine();
			System.out.print("Año publicacion: "); int ano = leer();
			System.out.print("Tamaño (MB): "); int tam = leer();
			System.out.print("URL: "); String url = sc.nextLine();
			System.out.print("Numero de licencias: "); int lic = leer();
			System.out.print("Narrador: "); String narrador = sc.nextLine();
			System.out.print("Duracion (minutos): "); int duracion = leer();
			System.out.print("Formato de audio (MP3/AAC/WAV): "); String formato = sc.nextLine();

			Audiolibro al = new Audiolibro(titulo, ed, ano, tam, url, lic, narrador, duracion, formato);
			gestor.registrarMaterial(b, al);
			System.out.println("Audiolibro registrado");
		} catch (Exception e) {
			System.out.println("Error al registrar audiolibro: " + e.getMessage());
		}
	}

	// Pide los datos del ebook y lo registra
	private static void altaEbook(Bibliotecario b) {
		try {
			System.out.print("Titulo: "); String titulo = sc.nextLine();
			System.out.print("Editorial: "); String ed = sc.nextLine();
			System.out.print("Año publicacion: "); int ano = leer();
			System.out.print("Tamaño (MB): "); int tam = leer();
			System.out.print("URL: "); String url = sc.nextLine();
			System.out.print("Numero de licencias: "); int lic = leer();
			System.out.print("Formato (PDF/EPUB): "); String fmt = sc.nextLine();

			Ebook ebook = new Ebook(titulo, ed, ano, tam, url, lic, fmt);
			gestor.registrarMaterial(b, ebook);
			System.out.println("Ebook registrado");
		} catch (Exception e) {
			System.out.println("Error al registrar ebook: " + e.getMessage());
		}
	}

	// Pide el ID del material fisico y agrega un ejemplar o copia nueva con su codigo y ubicacion
	private static void altaEjemplar(Bibliotecario b) {
		mostrarCatalogo();
		System.out.print("ID del material fisico: "); String id = sc.nextLine().trim();
		System.out.print("Codigo de barras: "); String cod = sc.nextLine().trim();
		System.out.print("Ubicacion: "); String ubi = sc.nextLine().trim();

		try {
			gestor.agregarEjemplar(b, id, cod, ubi);
			System.out.println("Ejemplar agregado correctamente");
		} catch (BibliotecaException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Pide el ID del material y lo elimina del catalogo si se puede
	private static void bajaMaterial(Bibliotecario b) {
		mostrarCatalogo();
		System.out.print("ID del material a dar de baja: ");
		String id = sc.nextLine().trim();
		try {
			gestor.darDeBaja(b, id);
			System.out.println("Material eliminado del catalogo");
		} catch (BibliotecaException e) {
			System.out.println("Error: " + e.getMessage());
		}
	}

	// Consulta todos los prestamos con multas sin pagar y muestra quien debe y cuanto
	private static void verMultas() {
		List<Prestamo> conMultas = gestor.getServicioPrestamos().prestamosConMultas();
		if (conMultas.isEmpty()) {
			System.out.println("No hay multas pendientes");
			return;
		}
		for (Prestamo p : conMultas) {
			System.out.println("Usuario: " + p.getUsuario().getNombre() + " | Prestamo: " + p.getId() + " | Multa: $" + p.getMulta().getMonto());
		}
	}

	// Lee el texto del teclado y lo convierte a numero, si es invalido da -1
	private static int leer() {
		try {
			return Integer.parseInt(sc.nextLine().trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	// Datos iniciales de prueba
	private static void cargarDatosPrueba() {
		try {
			Bibliotecario admin = new Bibliotecario("Carlos Diaz", "admin@biblio.com", "1234", "Matutino");
			Usuario u1 = new Usuario("Bernardo", "bernardo@gmail.com", "1234", 3);
			Usuario u2 = new Usuario("Luis", "luis@gmail.com", "1234", 2);

			gestor.registrarPersona(admin);
			gestor.registrarPersona(u1);
			gestor.registrarPersona(u2);

			Libro l1 = new Libro("1984", "DEBOLSILLO", 1949, "978-607-311-633-6", "George Orwell", 390, "Ciencia ficcion", false);
			l1.agregarEjemplar("2674883381171", "Pasillo A - Estante 2");
			l1.agregarEjemplar("4590335725371", "Pasillo A - Estante 2");

			Libro l2 = new Libro("100 años de soledad", "Planeta", 2015, "978-607-07-2879-2", "Gabriel Marquez", 464, "Novela", true);
			l2.agregarEjemplar("3895956927043", "Pasillo H - Estante 11");

			Ebook eb1 = new Ebook("Turing y la maquina", "ITESO", 2018, 102, "https://biblio.com/turing-y-la-maquina", 1, "PDF");

			gestor.registrarMaterial(admin, l1);
			gestor.registrarMaterial(admin, l2);
			gestor.registrarMaterial(admin, eb1);
		} catch (BibliotecaException e) {
			System.out.println("Error al cargar datos: " + e.getMessage());
		}
	}}