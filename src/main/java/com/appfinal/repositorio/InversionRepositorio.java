package com.appfinal.repositorio;

import com.appfinal.modelo.Inversion;
import com.appfinal.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InversionRepositorio extends JpaRepository<Inversion, Integer> {
    List<Inversion> findByUsuario(Usuario usuario);
    List<Inversion> findByUsuarioAndEstado(Usuario usuario, String estado);
}
