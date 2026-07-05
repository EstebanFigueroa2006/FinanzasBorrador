package com.appfinal.repositorio;

import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransaccionRepositorio extends JpaRepository<Transaccion, Integer> {
    List<Transaccion> findByUsuario(Usuario usuario);
    List<Transaccion> findByUsuarioAndTipo(Usuario usuario, String tipo);
}
