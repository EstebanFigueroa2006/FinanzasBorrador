package com.appfinal.negocio;

import com.appfinal.modelo.CuentaBancaria;
import com.appfinal.modelo.Usuario;
import com.appfinal.repositorio.CuentaRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestorCuentas {

    @Autowired
    private CuentaRepositorio repositorio;

    // RF1 - Registrar cuenta bancaria
    public CuentaBancaria registrarCuenta(String banco, String tipoCuenta, double saldoInicial, Usuario usuario) {
        CuentaBancaria cuenta = new CuentaBancaria(banco, tipoCuenta, saldoInicial, usuario);
        cuenta.registrar();
        return repositorio.save(cuenta);
    }

    // RF2 - Calcular saldo total del usuario
    public double calcularSaldoTotal(Usuario usuario) {
        return repositorio.findByUsuarioAndActivaTrue(usuario)
                .stream()
                .mapToDouble(CuentaBancaria::getSaldo)
                .sum();
    }

    // Listar cuentas de un usuario
    public List<CuentaBancaria> listarCuentas(Usuario usuario) {
        return repositorio.findByUsuario(usuario);
    }

    // Listar cuentas activas de un usuario
    public List<CuentaBancaria> listarCuentasActivas(Usuario usuario) {
        return repositorio.findByUsuarioAndActivaTrue(usuario);
    }

    // Actualizar saldo de una cuenta
    public CuentaBancaria actualizarSaldo(CuentaBancaria cuenta, double monto) {
        cuenta.actualizarSaldo(monto);
        return repositorio.save(cuenta);
    }

    // Desactivar cuenta
    public CuentaBancaria desactivarCuenta(CuentaBancaria cuenta) {
        cuenta.setActiva(false);
        return repositorio.save(cuenta);
    }

    // Eliminar cuenta
    public void eliminarCuenta(int idCuenta) {
        repositorio.deleteById(idCuenta);
    }

    // Actualizar cuenta
    public CuentaBancaria actualizar(CuentaBancaria cuenta) {
        return repositorio.save(cuenta);
    }
}
