package com.appfinal.negocio;

import com.appfinal.modelo.Usuario;
import com.vaadin.flow.server.VaadinSession;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

@Service
@SessionScope
public class SesionUsuario {

    private static final String KEY = "usuarioActual";

    public Usuario getUsuarioActual() {
        VaadinSession vs = VaadinSession.getCurrent();
        if (vs != null) return (Usuario) vs.getAttribute(KEY);
        return null;
    }

    public void setUsuarioActual(Usuario usuario) {
        VaadinSession vs = VaadinSession.getCurrent();
        if (vs != null) vs.setAttribute(KEY, usuario);
    }

    public boolean estaAutenticado() {
        return getUsuarioActual() != null;
    }

    public void cerrarSesion() {
        VaadinSession vs = VaadinSession.getCurrent();
        if (vs != null) vs.setAttribute(KEY, null);
    }
}
