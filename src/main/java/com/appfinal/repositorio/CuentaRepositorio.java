package com.appfinal.repositorio;

import com.appfinal.modelo.CuentaBancaria;
import com.appfinal.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CuentaRepositorio extends JpaRepository<CuentaBancaria, Integer> {
    List<CuentaBancaria> findByUsuario(Usuario usuario);
    List<CuentaBancaria> findByUsuarioAndActivaTrue(Usuario usuario);
}
