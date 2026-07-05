package com.appfinal.modelo;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "reportes_financieros")
public class ReporteFinanciero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idReporte;

    private String periodo;
    private double totalIngresos;
    private double totalGastos;
    private double saldeNeto;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    public ReporteFinanciero() {}

    public ReporteFinanciero(String periodo, Usuario usuario) {
        this.periodo = periodo;
        this.usuario = usuario;
        calcularDatos();
    }

    private void calcularDatos() {
        if (usuario == null) return;
        this.totalIngresos = usuario.getTransacciones().stream()
                .filter(t -> "INGRESO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();
        this.totalGastos = usuario.getTransacciones().stream()
                .filter(t -> "GASTO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();
        this.saldeNeto = totalIngresos - totalGastos;
    }

    public void generarReporte() {
        calcularDatos();
    }

    public double calcularSaldoNeto() {
        return totalIngresos - totalGastos;
    }

    public List<String> generarRecomendaciones() {
        List<String> recomendaciones = new java.util.ArrayList<>();
        double ratio = totalGastos / (totalIngresos > 0 ? totalIngresos : 1);

        if (ratio > 0.9) {
            recomendaciones.add("⚠ Tus gastos superan el 90% de tus ingresos. Reduce gastos no esenciales.");
        } else if (ratio > 0.7) {
            recomendaciones.add("📊 Tus gastos están entre el 70–90% de tus ingresos. Considera ahorrar más.");
        } else {
            recomendaciones.add("✅ Excelente control financiero. Tus gastos están por debajo del 70% de tus ingresos.");
        }

        if (usuario != null && usuario.getInversiones().isEmpty()) {
            recomendaciones.add("💡 No tienes inversiones activas. Considera invertir parte de tus ahorros.");
        }

        double saldoTotalCuentas = usuario != null ? usuario.getCuentas().stream()
                .mapToDouble(CuentaBancaria::getSaldo).sum() : 0;
        if (saldoTotalCuentas < 500) {
            recomendaciones.add("🏦 Saldo en cuentas bajo ($" + String.format("%.2f", saldoTotalCuentas) + "). Procura mantener un fondo de emergencia.");
        }

        if (totalGastos > 0) {
            recomendaciones.add("📈 Lleva un registro mensual de tus gastos por categoría para identificar áreas de mejora.");
        }

        return recomendaciones;
    }

    // Getters y Setters
    public int getIdReporte() { return idReporte; }
    public void setIdReporte(int idReporte) { this.idReporte = idReporte; }
    public String getPeriodo() { return periodo; }
    public void setPeriodo(String periodo) { this.periodo = periodo; }
    public double getTotalIngresos() { return totalIngresos; }
    public void setTotalIngresos(double totalIngresos) { this.totalIngresos = totalIngresos; }
    public double getTotalGastos() { return totalGastos; }
    public void setTotalGastos(double totalGastos) { this.totalGastos = totalGastos; }
    public double getSaldeNeto() { return saldeNeto; }
    public void setSaldeNeto(double saldeNeto) { this.saldeNeto = saldeNeto; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
}
