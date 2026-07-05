package com.appfinal.negocio;

import com.appfinal.modelo.Usuario;
import com.appfinal.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GestorUsuarios {

    @Autowired
    private UsuarioRepositorio repositorio;

    // Registrar nuevo usuario
    public Usuario registrar(String nombre, String email, String contrasena) {
        if (repositorio.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
        }
        Usuario u = new Usuario(nombre, email, contrasena);
        u.registrar();
        return repositorio.save(u);
    }

    // Autenticación
    public Optional<Usuario> autenticar(String email, String contrasena) {
        return repositorio.findByEmail(email)
                .filter(u -> u.iniciarSesion(email, contrasena));
    }

    // Buscar por email
    public Optional<Usuario> buscarPorEmail(String email) {
        return repositorio.findByEmail(email);
    }

    // Obtener todos los usuarios
    public java.util.List<Usuario> listarTodos() {
        return repositorio.findAll();
    }

    // Actualizar usuario
    public Usuario actualizar(Usuario usuario) {
        return repositorio.save(usuario);
    }

    // Eliminar usuario
    public void eliminar(int id) {
        repositorio.deleteById(id);
    }
}
