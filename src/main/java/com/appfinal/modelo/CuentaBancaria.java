package com.appfinal.modelo;

import jakarta.persistence.*;

@Entity
@Table(name = "cuentas_bancarias")
public class CuentaBancaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idCuenta;

    private String banco;
    private String tipoCuenta;
    private double saldo;
    private double moneda;
    private boolean activa;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public CuentaBancaria() {}

    public CuentaBancaria(String banco, String tipoCuenta, double saldo, Usuario usuario) {
        this.banco = banco;
        this.tipoCuenta = tipoCuenta;
        this.saldo = saldo;
        this.moneda = saldo;
        this.activa = true;
        this.usuario = usuario;
    }

    public void registrar() {
        this.activa = true;
    }

    public double calcularSaldoTotal() {
        return this.saldo;
    }

    public void actualizarSaldo(double monto) {
        this.saldo += monto;
    }

    // Getters y Setters
    public int getIdCuenta() { return idCuenta; }
    public void setIdCuenta(int idCuenta) { this.idCuenta = idCuenta; }
    public String getBanco() { return banco; }
    public void setBanco(String banco) { this.banco = banco; }
    public String getTipoCuenta() { return tipoCuenta; }
    public void setTipoCuenta(String tipoCuenta) { this.tipoCuenta = tipoCuenta; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public double getMoneda() { return moneda; }
    public void setMoneda(double moneda) { this.moneda = moneda; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    @Override
    public String toString() {
        return banco + " - " + tipoCuenta + " ($" + String.format("%.2f", saldo) + ")";
    }
}
