/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package model;

public class Vuelo {
    // Identificación del vuelo
    private String codigo;
    private String destino;
    private String horaSalida;
    private String puerta;

    // Precio del boleto asociado al vuelo
    private double precio;

    // Constructor
    public Vuelo(String codigo, String destino, String horaSalida, String puerta, double precio) {
        this.codigo = codigo;
        this.destino = destino;
        this.horaSalida = horaSalida;
        this.puerta = puerta;
        this.precio = precio;
    }

    // Getters y Setters (utilizados por las interfaces para editar información)
    public String getCodigo() { return codigo; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public String getHoraSalida() { return horaSalida; }
    public void setHoraSalida(String horaSalida) { this.horaSalida = horaSalida; }

    public String getPuerta() { return puerta; }
    public void setPuerta(String puerta) { this.puerta = puerta; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    // Cómo se mostrará el vuelo en listas desplegables o tablas
    @Override
    public String toString() {
        return codigo + " - " + destino + " ($" + precio + ")";
    }
}