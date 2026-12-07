package BibliotecaApp;

abstract class MaterialDigital extends Material implements Digital{
	protected int tamanoMb;
	protected String url;
	protected int numLicencias;
	
	// Realiza verificaciones de tamaño, licencias y url, ya que son necesarios para prestar y reservar
	public MaterialDigital(String id, String titulo, String editorial, int ano, int tamano, String url, int licencias) throws MaterialDigitalInvalidoException {
		super(id, titulo, editorial, ano);
		if (tamano <= 0) {
			throw new MaterialDigitalInvalidoException("El tamaño debe ser mayor a 0");
		}
		if (licencias <= 0) {
			throw new MaterialDigitalInvalidoException("El numero de licencias debe ser mayor a 0");
		}
		if (url == null || url.trim().isEmpty()) {
			throw new MaterialDigitalInvalidoException("Debe existir el url");
		}
		this.tamanoMb = tamano;
		this.url = url.trim();
		this.numLicencias = licencias;
	}
	
	public int getNumLicencias() {
		return numLicencias;
	}
	
	public int getTamanoMb() {
		return tamanoMb;
	}

	public String getUrl() {
		return url;
	}
	
	public void ocuparLicencia() {
		if(this.numLicencias > 0) {
			this.numLicencias--;
		}
	}
	
	public void desocuparLicencia() {
		this.numLicencias++;
	}

	@Override
	public String toString() {
		return super.toString() + " | Digital (" + tamanoMb + " MB) | Licencias: " + numLicencias;
	}
	//Genera enlace si existen licencias
	@Override
	public String generarEnlace() {
		if(!verificarLicencia()) {
			return null;
		}
		return this.url;
	}

	@Override
	public boolean verificarLicencia() {
		return this.numLicencias > 0;
	}
}
