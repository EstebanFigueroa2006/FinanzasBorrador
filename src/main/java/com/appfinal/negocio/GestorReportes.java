package com.appfinal.negocio;

import com.appfinal.modelo.ReporteFinanciero;
import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import com.appfinal.repositorio.ReporteRepositorio;
import com.appfinal.repositorio.TransaccionRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class GestorReportes {

    @Autowired
    private ReporteRepositorio repositorio;

    @Autowired
    private TransaccionRepositorio transaccionRepositorio;

    // RF7 - Generar reporte con cálculo directo desde BD
    public ReporteFinanciero generarReporte(Usuario usuario) {
        String periodo = YearMonth.now()
                .format(DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es")));
        return crearYGuardar(usuario, periodo);
    }

    private ReporteFinanciero crearYGuardar(Usuario usuario, String periodo) {
        // Calcular directamente desde BD para evitar problemas de lazy loading
        List<Transaccion> todas = transaccionRepositorio.findByUsuario(usuario);

        double totalIngresos = todas.stream()
                .filter(t -> "INGRESO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();

        double totalGastos = todas.stream()
                .filter(t -> "GASTO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();

        ReporteFinanciero reporte = new ReporteFinanciero();
        reporte.setPeriodo(periodo);
        reporte.setUsuario(usuario);
        reporte.setTotalIngresos(totalIngresos);
        reporte.setTotalGastos(totalGastos);
        reporte.setSaldeNeto(totalIngresos - totalGastos);

        return repositorio.save(reporte);
    }

    // RF8 - Recomendaciones
    public List<String> generarRecomendaciones(Usuario usuario) {
        List<Transaccion> todas = transaccionRepositorio.findByUsuario(usuario);

        double totalIngresos = todas.stream()
                .filter(t -> "INGRESO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();

        double totalGastos = todas.stream()
                .filter(t -> "GASTO".equals(t.getTipo()))
                .mapToDouble(Transaccion::getMonto).sum();

        List<String> recomendaciones = new ArrayList<>();
        double ratio = totalGastos / (totalIngresos > 0 ? totalIngresos : 1);

        if (ratio > 0.9) {
            recomendaciones.add("⚠ Tus gastos superan el 90% de tus ingresos. Reduce gastos no esenciales urgentemente.");
        } else if (ratio > 0.7) {
            recomendaciones.add("📊 Tus gastos están entre el 70–90% de tus ingresos. Considera ahorrar más.");
        } else if (totalIngresos > 0) {
            recomendaciones.add("✅ Excelente control financiero. Tus gastos están por debajo del 70% de tus ingresos.");
        } else {
            recomendaciones.add("💡 Registra tus ingresos para recibir recomendaciones personalizadas.");
        }

        if (usuario.getInversiones() == null || usuario.getInversiones().isEmpty()) {
            recomendaciones.add("💹 No tienes inversiones activas. Considera invertir parte de tus ahorros.");
        }

        if (totalGastos > 0) {
            recomendaciones.add("📈 Revisa mensualmente tus gastos por categoría para identificar áreas de mejora.");
        }

        if (totalIngresos - totalGastos > 0) {
            recomendaciones.add("🏦 Tienes un saldo positivo de $" + String.format("%.2f", totalIngresos - totalGastos) + ". ¡Buen momento para ahorrar o invertir!");
        }

        return recomendaciones;
    }

    public List<ReporteFinanciero> historialReportes(Usuario usuario) {
        return repositorio.findByUsuario(usuario);
    }

    public void eliminar(int id) {
        repositorio.deleteById(id);
    }
}
