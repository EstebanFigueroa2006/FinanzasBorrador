package com.appfinal.repositorio;

import com.appfinal.modelo.ReporteFinanciero;
import com.appfinal.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReporteRepositorio extends JpaRepository<ReporteFinanciero, Integer> {
    List<ReporteFinanciero> findByUsuario(Usuario usuario);
}
