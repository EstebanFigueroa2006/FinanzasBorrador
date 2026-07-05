package com.appfinal.modelo;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "transacciones")
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idTransaccion;

    private String tipo; // "GASTO" o "INGRESO"
    private double monto;
    private String categoria;
    private LocalDate fecha;
    private String descripcion;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public Transaccion() {}

    public Transaccion(String tipo, double monto, String categoria, LocalDate fecha, String descripcion, Usuario usuario) {
        this.tipo = tipo;
        this.monto = monto;
        this.categoria = categoria;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.usuario = usuario;
    }

    public void registrar() {
        if (this.fecha == null) this.fecha = LocalDate.now();
    }

    public String clasificarGasto() {
        return this.categoria;
    }

    public String obtenerResumen() {
        return tipo + " | $" + String.format("%.2f", monto) + " | " + categoria + " | " + fecha;
    }

    // Getters y Setters
    public int getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(int idTransaccion) { this.idTransaccion = idTransaccion; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
