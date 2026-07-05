package com.appfinal.negocio;

import com.appfinal.modelo.Inversion;
import com.appfinal.modelo.Usuario;
import com.appfinal.repositorio.InversionRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class GestorInversiones {

    @Autowired
    private InversionRepositorio repositorio;

    // RF5 - Registrar inversión
    public Inversion registrar(String tipo, double montoInvertido, double rendimientoEsperado, LocalDate fechaInicio, Usuario usuario) {
        Inversion inv = new Inversion(tipo, montoInvertido, rendimientoEsperado, fechaInicio, usuario);
        inv.registrar();
        return repositorio.save(inv);
    }

    // RF6 - Calcular rendimiento de una inversión
    public double calcularRendimiento(Inversion inversion) {
        return inversion.calcularRendimiento();
    }

    // Rendimiento total de todas las inversiones activas
    public double rendimientoTotalActivo(Usuario usuario) {
        return repositorio.findByUsuarioAndEstado(usuario, "ACTIVA")
                .stream()
                .mapToDouble(Inversion::calcularRendimiento)
                .sum();
    }

    // Listar inversiones de un usuario
    public List<Inversion> listarPorUsuario(Usuario usuario) {
        return repositorio.findByUsuario(usuario);
    }

    // Listar inversiones activas
    public List<Inversion> listarActivas(Usuario usuario) {
        return repositorio.findByUsuarioAndEstado(usuario, "ACTIVA");
    }

    // Cerrar inversión
    public Inversion cerrarInversion(Inversion inv) {
        inv.setEstado("CERRADA");
        return repositorio.save(inv);
    }

    // Eliminar inversión
    public void eliminar(int id) {
        repositorio.deleteById(id);
    }

    // Actualizar inversión
    public Inversion actualizar(Inversion inv) {
        return repositorio.save(inv);
    }
}
