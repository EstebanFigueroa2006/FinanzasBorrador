package com.appfinal.negocio;

import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import com.appfinal.repositorio.TransaccionRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GestorTransacciones {

    @Autowired
    private TransaccionRepositorio repositorio;

    // RF3 - Registrar gasto o ingreso
    public Transaccion registrar(String tipo, double monto, String categoria, LocalDate fecha, String descripcion, Usuario usuario) {
        Transaccion t = new Transaccion(tipo, monto, categoria, fecha, descripcion, usuario);
        t.registrar();
        return repositorio.save(t);
    }

    // RF4 - Clasificar gastos por categoría
    public Map<String, Double> clasificarGastosPorCategoria(Usuario usuario) {
        return repositorio.findByUsuarioAndTipo(usuario, "GASTO")
                .stream()
                .collect(Collectors.groupingBy(
                        Transaccion::getCategoria,
                        Collectors.summingDouble(Transaccion::getMonto)
                ));
    }

    // Listar todas las transacciones de un usuario
    public List<Transaccion> listarPorUsuario(Usuario usuario) {
        return repositorio.findByUsuario(usuario);
    }

    // Listar solo gastos
    public List<Transaccion> listarGastos(Usuario usuario) {
        return repositorio.findByUsuarioAndTipo(usuario, "GASTO");
    }

    // Listar solo ingresos
    public List<Transaccion> listarIngresos(Usuario usuario) {
        return repositorio.findByUsuarioAndTipo(usuario, "INGRESO");
    }

    // Calcular total de ingresos
    public double totalIngresos(Usuario usuario) {
        return listarIngresos(usuario).stream().mapToDouble(Transaccion::getMonto).sum();
    }

    // Calcular total de gastos
    public double totalGastos(Usuario usuario) {
        return listarGastos(usuario).stream().mapToDouble(Transaccion::getMonto).sum();
    }

    // Eliminar transacción
    public void eliminar(int id) {
        repositorio.deleteById(id);
    }

    // Actualizar transacción
    public Transaccion actualizar(Transaccion t) {
        return repositorio.save(t);
    }
}
