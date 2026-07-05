package com.appfinal.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "inversiones")
public class Inversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idInversion;

    private String tipo; // Cripto, Acciones, Ahorros, etc.
    private double montoInvertido;
    private double rendimientoEsperado; // porcentaje
    private LocalDate fechaInicio;
    private String estado; // ACTIVA, CERRADA

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public Inversion() {}

    public Inversion(String tipo, double montoInvertido, double rendimientoEsperado, LocalDate fechaInicio, Usuario usuario) {
        this.tipo = tipo;
        this.montoInvertido = montoInvertido;
        this.rendimientoEsperado = rendimientoEsperado;
        this.fechaInicio = fechaInicio;
        this.estado = "ACTIVA";
        this.usuario = usuario;
    }

    public void registrar() {
        this.estado = "ACTIVA";
    }

    public double calcularRendimiento() {
        return montoInvertido * (rendimientoEsperado / 100.0);
    }

    public String obtenerEstado() {
        return estado;
    }

    // Getters y Setters
    public int getIdInversion() { return idInversion; }
    public void setIdInversion(int idInversion) { this.idInversion = idInversion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getMontoInvertido() { return montoInvertido; }
    public void setMontoInvertido(double montoInvertido) { this.montoInvertido = montoInvertido; }
    public double getRendimientoEsperado() { return rendimientoEsperado; }
    public void setRendimientoEsperado(double rendimientoEsperado) { this.rendimientoEsperado = rendimientoEsperado; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    @Override
    public String toString() {
        return tipo + " | $" + String.format("%.2f", montoInvertido) + " | " + rendimientoEsperado + "%";
    }
}
