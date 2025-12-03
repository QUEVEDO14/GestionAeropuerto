package model;

// HERENCIA: Pasajero hereda de Persona
public class Pasajero extends Persona {
    
    // Estados posibles del pasajero durante su proceso aeroportuario
    // Se agregó CANCELADO para cubrir anulaciones de viaje
    public enum Estado { CHECK_IN, SEGURIDAD, MIGRACIONES, EN_SALA, EMBARCADO, CANCELADO }

    private double equipaje; 
    private Vuelo vuelo;
    private Estado estado;
    
    // --- NUEVOS ATRIBUTOS ---
    private boolean esVip;       // Indica si el pasajero es VIP
    private String asiento;      // Número/código de asiento asignado

    // CONSTRUCTOR
    public Pasajero(String nombre, String documento, double equipaje, Vuelo vuelo) {
        super(nombre, documento); 
        this.equipaje = equipaje;
        this.vuelo = vuelo;
        this.estado = Estado.CHECK_IN;  // Estado inicial obligatorio
        
        // Valores por defecto para los nuevos atributos
        this.esVip = false; 
        this.asiento = "SIN_ASIGNAR";
    }

    // --- MÉTODOS GET Y SET ---
    public void setEquipaje(double equipaje) { this.equipaje = equipaje; }
    public void setVuelo(Vuelo vuelo) { this.vuelo = vuelo; }
    
    public boolean isEsVip() { return esVip; }
    public void setEsVip(boolean esVip) { this.esVip = esVip; }

    public String getAsiento() { return asiento; }
    public void setAsiento(String asiento) { this.asiento = asiento; }

    public double getEquipaje() { return equipaje; }
    public Vuelo getVuelo() { return vuelo; }
    public Estado getEstado() { return estado; }

    // --- LÓGICA DE NEGOCIO ---
    
    /**
     * Avanza el estado del pasajero según el flujo normal del aeropuerto.
     * No avanza desde EMBARCADO ni CANCELADO, porque ya es un estado final.
     */
    public void avanzarEtapa() {
        switch (this.estado) {
            case CHECK_IN -> this.estado = Estado.SEGURIDAD;
            case SEGURIDAD -> this.estado = Estado.MIGRACIONES;
            case MIGRACIONES -> this.estado = Estado.EN_SALA;
            case EN_SALA -> this.estado = Estado.EMBARCADO;
        }
    }
    
    /**
     * Permite asignar el estado del pasajero desde un texto (por ejemplo, desde BD).
     * Si el texto no coincide, por seguridad coloca CHECK_IN.
     */
    public void setEstadoString(String nombreEstado) {
        try {
            this.estado = Estado.valueOf(nombreEstado);
        } catch (Exception e) {
            this.estado = Estado.CHECK_IN;
        }
    }

    /**
     * Calcula el costo total del boleto del pasajero.
     * Considera recargos por VIP y equipaje extra.
     * Cumple RF13 y RF33.
     */
    public double calcularCostoTotal() {
        if (vuelo == null) return 0.0;
        
        double total = vuelo.getPrecio();
        
        // Recargo por servicio VIP
        if (esVip) {
            total += 100.00; 
        }
        
        // Recargo por exceso de equipaje (más de 23 kg)
        if (equipaje > 23.0) {
            total += 50.00;
        }
        
        return total;
    }

    /**
     * Devuelve un mensaje descriptivo según el estado del pasajero.
     * Utilizado para notificaciones (RF25).
     */
    public String getMensajeAlerta() {
        switch (estado) {
            case CHECK_IN:
                return "Pasajero registrando equipaje en mostrador.";
            case SEGURIDAD:
                return "Pasajero en proceso de revisión de seguridad.";
            case MIGRACIONES:
                return "Pasajero validando documentación en migraciones.";
            case EN_SALA:
                return "¡LISTO! Pasajero esperando en sala de embarque.";
            case EMBARCADO:
                return "✅ A BORDO. Pasajero volando hacia su destino.";
            case CANCELADO:
                return "⛔ VUELO ANULADO. El pasajero canceló su viaje.";
            default:
                return "Sin información.";
        }
    }
}
