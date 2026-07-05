package com.appfinal.interfaz;

import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.GestorUsuarios;
import com.appfinal.negocio.SesionUsuario;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

@Route("login")
@PageTitle("FinanzApp - Inicia sesión")
@AnonymousAllowed
public class LoginView extends VerticalLayout {

    private final GestorUsuarios gestorUsuarios;
    private final SesionUsuario sesion;

    // Paneles intercambiables
    private final VerticalLayout panelLogin    = new VerticalLayout();
    private final VerticalLayout panelRegistro = new VerticalLayout();

    @Autowired
    public LoginView(GestorUsuarios gestorUsuarios, SesionUsuario sesion) {
        this.gestorUsuarios = gestorUsuarios;
        this.sesion = sesion;

        if (sesion.estaAutenticado()) {
            UI.getCurrent().navigate(DashboardView.class);
            return;
        }

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle()
            .set("background", "linear-gradient(160deg, #052E2B 0%, #0F766E 60%, #052E2B 100%)")
            .set("min-height", "100vh");

        // ── Card principal ──
        VerticalLayout card = new VerticalLayout();
        card.setWidth("440px");
        card.setMaxWidth("95vw");
        card.setPadding(false);
        card.setSpacing(false);
        card.getStyle()
            .set("background",    "#0d3530")
            .set("border-radius", "20px")
            .set("border",        "2px solid #0F766E")
            .set("box-shadow",    "0 32px 80px rgba(5,46,43,0.8)")
            .set("padding",       "36px 36px 32px 36px");

        // Logo
        Span icon = new Span("💰");
        icon.getStyle().set("font-size","2.8rem").set("display","block").set("text-align","center");

        H2 titulo = new H2("FinanzApp");
        titulo.getStyle()
            .set("color","#34D399").set("margin","4px 0 2px 0")
            .set("font-size","1.9rem").set("font-weight","700").set("text-align","center");

        Paragraph subtitulo = new Paragraph("Gestiona tus finanzas personales");
        subtitulo.getStyle()
            .set("color","#A7F3D0").set("margin","0 0 24px 0")
            .set("font-size","0.85rem").set("text-align","center");

        card.add(icon, titulo, subtitulo);

        // ── Tabs manuales con contraste garantizado ──
        Div tabsRow = new Div();
        tabsRow.setWidthFull();
        tabsRow.getStyle()
            .set("display","flex").set("border-bottom","2px solid #0F766E")
            .set("margin-bottom","24px");

        Div tabLogin    = crearTab("Iniciar sesión", true);
        Div tabRegistro = crearTab("Crear cuenta",   false);

        tabsRow.add(tabLogin, tabRegistro);
        card.add(tabsRow);

        // ── Contenido de paneles ──
        construirPanelLogin();
        construirPanelRegistro();
        panelRegistro.setVisible(false);
        card.add(panelLogin, panelRegistro);

        // Lógica de tabs
        tabLogin.addClickListener(e -> {
            activarTab(tabLogin);   desactivarTab(tabRegistro);
            panelLogin.setVisible(true); panelRegistro.setVisible(false);
        });
        tabRegistro.addClickListener(e -> {
            activarTab(tabRegistro); desactivarTab(tabLogin);
            panelLogin.setVisible(false); panelRegistro.setVisible(true);
        });

        Paragraph footer = new Paragraph("UDLA · Programación II · 2026");
        footer.getStyle()
            .set("color","#A7F3D0").set("opacity","0.5")
            .set("font-size","0.7rem").set("text-align","center").set("margin-top","20px");

        add(card, footer);
    }

    private Div crearTab(String texto, boolean activo) {
        Div tab = new Div(new Span(texto));
        tab.getStyle()
            .set("flex","1").set("text-align","center").set("padding","10px 0")
            .set("cursor","pointer").set("font-weight","600").set("font-size","0.92rem")
            .set("transition","all 0.2s");
        if (activo) activarTab(tab); else desactivarTab(tab);
        return tab;
    }

    private void activarTab(Div tab) {
        tab.getStyle()
            .set("color","#34D399")
            .set("border-bottom","3px solid #34D399")
            .set("margin-bottom","-2px");
    }
    private void desactivarTab(Div tab) {
        tab.getStyle()
            .set("color","#A7F3D0")
            .set("border-bottom","3px solid transparent")
            .set("margin-bottom","-2px");
    }

    private void construirPanelLogin() {
        panelLogin.setPadding(false);
        panelLogin.setSpacing(true);

        EmailField emailField = new EmailField("Correo electrónico");
        emailField.setWidthFull();
        emailField.setPlaceholder("tu@correo.com");
        styleField(emailField);

        PasswordField passField = new PasswordField("Contraseña");
        passField.setWidthFull();
        styleField(passField);

        Button btnLogin = new Button("Iniciar sesión", e -> {
            String email = emailField.getValue().trim();
            String pass  = passField.getValue();
            if (email.isEmpty() || pass.isEmpty()) { error("Completa todos los campos."); return; }
            Optional<Usuario> u = gestorUsuarios.autenticar(email, pass);
            if (u.isPresent()) { sesion.setUsuarioActual(u.get()); UI.getCurrent().navigate(DashboardView.class); }
            else error("Correo o contraseña incorrectos.");
        });
        btnLogin.setWidthFull();
        styleBoton(btnLogin);

        panelLogin.add(emailField, passField, btnLogin);
    }

    private void construirPanelRegistro() {
        panelRegistro.setPadding(false);
        panelRegistro.setSpacing(true);

        TextField nombreField = new TextField("Nombre completo");
        nombreField.setWidthFull();
        nombreField.setPlaceholder("Ej: Julián Jiménez");
        styleField(nombreField);

        EmailField emailField = new EmailField("Correo electrónico");
        emailField.setWidthFull();
        emailField.setPlaceholder("tu@correo.com");
        styleField(emailField);

        PasswordField passField    = new PasswordField("Contraseña");
        passField.setWidthFull();
        styleField(passField);

        PasswordField confirmField = new PasswordField("Confirmar contraseña");
        confirmField.setWidthFull();
        styleField(confirmField);

        Button btnRegistrar = new Button("Crear cuenta", e -> {
            String nombre  = nombreField.getValue().trim();
            String email   = emailField.getValue().trim();
            String pass    = passField.getValue();
            String confirm = confirmField.getValue();
            if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) { error("Completa todos los campos."); return; }
            if (!pass.equals(confirm)) { error("Las contraseñas no coinciden."); return; }
            if (pass.length() < 4)    { error("Mínimo 4 caracteres en la contraseña."); return; }
            try {
                sesion.setUsuarioActual(gestorUsuarios.registrar(nombre, email, pass));
                exito("¡Cuenta creada exitosamente!");
                UI.getCurrent().navigate(DashboardView.class);
            } catch (IllegalArgumentException ex) { error(ex.getMessage()); }
        });
        btnRegistrar.setWidthFull();
        styleBoton(btnRegistrar);

        panelRegistro.add(nombreField, emailField, passField, confirmField, btnRegistrar);
    }

    // Campos con fondo oscuro visible y texto blanco
    private void styleField(com.vaadin.flow.component.Component f) {
        f.getElement().getStyle()
            .set("--vaadin-input-field-background",             "#072e28")
            .set("--vaadin-input-field-border-color",           "#0F766E")
            .set("--vaadin-input-field-focused-border-color",   "#34D399")
            .set("--vaadin-input-field-label-color",            "#A7F3D0")
            .set("--vaadin-input-field-value-color",            "#ECFDF5")
            .set("--vaadin-input-field-placeholder-color",      "#5aaa90")
            .set("color", "#ECFDF5");
    }

    private void styleBoton(Button btn) {
        btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btn.getStyle()
            .set("background","linear-gradient(135deg,#0F766E,#34D399)")
            .set("color","#052E2B").set("border-radius","10px")
            .set("font-weight","700").set("height","46px").set("margin-top","8px");
    }

    private void error(String msg)  { Notification n = Notification.show(msg,3500,Notification.Position.MIDDLE); n.addThemeVariants(NotificationVariant.LUMO_ERROR); }
    private void exito(String msg)  { Notification n = Notification.show(msg,3000,Notification.Position.MIDDLE); n.addThemeVariants(NotificationVariant.LUMO_SUCCESS); }
}
