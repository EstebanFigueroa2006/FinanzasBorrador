package com.appfinal.interfaz;

import com.vaadin.flow.component.dependency.CssImport;
import com.appfinal.negocio.SesionUsuario;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLink;
import org.springframework.beans.factory.annotation.Autowired;

@CssImport("./styles/shared-styles.css")
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final SesionUsuario sesion;

    @Autowired
    public MainLayout(SesionUsuario sesion) {
        this.sesion = sesion;
        buildLayout();
    }

    private void buildLayout() {
        // ── NAVBAR ──
        DrawerToggle toggle = new DrawerToggle();
        toggle.getStyle().set("color", "#34D399");

        Span appName = new Span("💰 FinanzApp");
        appName.getStyle()
            .set("color", "#34D399")
            .set("font-size", "1.2rem")
            .set("font-weight", "700");

        String nombreUsuario = sesion.estaAutenticado() ? sesion.getUsuarioActual().getNombre() : "Invitado";
        Span userBadge = new Span("👤 " + nombreUsuario);
        userBadge.getStyle().set("color", "#A7F3D0").set("font-size", "0.85rem").set("margin-right", "8px");

        Button btnSalir = new Button("Salir", VaadinIcon.SIGN_OUT.create(), e -> {
            sesion.cerrarSesion();
            UI.getCurrent().navigate(LoginView.class);
        });
        btnSalir.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
        btnSalir.getStyle().set("color", "#f87171").set("font-size", "0.85rem");

        HorizontalLayout rightBar = new HorizontalLayout(userBadge, btnSalir);
        rightBar.setAlignItems(FlexComponent.Alignment.CENTER);
        rightBar.setSpacing(false);

        HorizontalLayout header = new HorizontalLayout(toggle, appName, rightBar);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(appName);
        header.getStyle()
            .set("background", "#052E2B")
            .set("border-bottom", "2px solid #0F766E")
            .set("padding", "0 16px")
            .set("height", "56px");

        addToNavbar(header);

        // ── DRAWER — botones manuales con RouterLink para evitar problemas de color ──
        VerticalLayout drawer = new VerticalLayout();
        drawer.setSizeFull();
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.getStyle()
            .set("background", "#052E2B")
            .set("border-right", "2px solid #0F766E");

        Span menuLabel = new Span("MENÚ");
        menuLabel.getStyle()
            .set("color", "#34D399")
            .set("font-size", "0.65rem")
            .set("font-weight", "700")
            .set("letter-spacing", "2px")
            .set("padding", "20px 16px 12px 16px")
            .set("display", "block");

        drawer.add(menuLabel);
        drawer.add(navItem("🏠", "Dashboard",     ""));
        drawer.add(navItem("💳", "Cuentas",        "cuentas"));
        drawer.add(navItem("💸", "Transacciones",  "transacciones"));
        drawer.add(navItem("📈", "Inversiones",    "inversiones"));
        drawer.add(navItem("📊", "Reporte",        "reporte"));

        addToDrawer(drawer);
    }

    /** Crea un ítem de navegación visible con texto blanco garantizado */
    private Div navItem(String icon, String label, String route) {
        Div item = new Div();
        item.getStyle()
            .set("display",        "flex")
            .set("align-items",    "center")
            .set("gap",            "10px")
            .set("padding",        "12px 20px")
            .set("cursor",         "pointer")
            .set("border-left",    "3px solid transparent")
            .set("transition",     "all 0.15s ease");

        Span iconSpan = new Span(icon);
        iconSpan.getStyle().set("font-size", "1rem");

        Span labelSpan = new Span(label);
        labelSpan.getStyle()
            .set("color",       "#ECFDF5")
            .set("font-size",   "0.92rem")
            .set("font-weight", "500");

        item.add(iconSpan, labelSpan);

        // Hover effect
        item.getElement().addEventListener("mouseover", e -> {
            item.getStyle()
                .set("background",   "rgba(52,211,153,0.12)")
                .set("border-left",  "3px solid #34D399");
            labelSpan.getStyle().set("color", "#34D399");
        });
        item.getElement().addEventListener("mouseout", e -> {
            item.getStyle()
                .set("background",  "transparent")
                .set("border-left", "3px solid transparent");
            labelSpan.getStyle().set("color", "#ECFDF5");
        });

        item.addClickListener(e -> UI.getCurrent().navigate(route));
        return item;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!sesion.estaAutenticado()) event.rerouteTo(LoginView.class);
    }
}
