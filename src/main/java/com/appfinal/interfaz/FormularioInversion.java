package com.appfinal.interfaz;

import com.appfinal.modelo.Inversion;
import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.GestorInversiones;
import com.appfinal.negocio.SesionUsuario;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@Route(value = "inversiones", layout = MainLayout.class)
@PageTitle("Inversiones · FinanzApp")
public class FormularioInversion extends VerticalLayout implements BeforeEnterObserver {

    private final GestorInversiones gestorInversiones;
    private final SesionUsuario sesion;
    private Grid<Inversion> grid;
    private Span rendimientoTotalSpan;

    @Autowired
    public FormularioInversion(GestorInversiones gestorInversiones, SesionUsuario sesion) {
        this.gestorInversiones = gestorInversiones;
        this.sesion = sesion;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!sesion.estaAutenticado()) { event.rerouteTo(LoginView.class); return; }
        buildUI();
    }

    private void buildUI() {
        removeAll();
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background", "#052E2B");

        Usuario usuario = sesion.getUsuarioActual();

        H2 titulo = new H2("📈 Inversiones");
        titulo.getStyle().set("color", "#ECFDF5").set("margin", "0");

        Paragraph desc = new Paragraph("RF5: Registra tus inversiones · RF6: Calcula rendimiento esperado");
        desc.getStyle().set("color", "#A7F3D0").set("margin", "0 0 16px 0").set("font-size", "0.85rem");

        // ── Tarjetas resumen ──
        double rendTotal  = gestorInversiones.rendimientoTotalActivo(usuario);
        double montoTotal = gestorInversiones.listarActivas(usuario).stream()
                            .mapToDouble(Inversion::getMontoInvertido).sum();

        FlexLayout totalesRow = new FlexLayout();
        totalesRow.setWidthFull();
        totalesRow.getStyle().set("display","flex").set("gap","12px").set("margin-bottom","20px").set("flex-wrap","wrap");

        // Card rendimiento total
        Div cardRend = new Div();
        cardRend.getStyle()
            .set("background","#0a2622").set("border","1px solid #34D39955")
            .set("border-radius","12px").set("padding","14px 20px").set("flex","1 1 180px");
        Span lblRend = new Span("Rendimiento total activo (RF6)");
        lblRend.getStyle().set("color","#A7F3D0").set("font-size","0.75rem").set("display","block");
        rendimientoTotalSpan = new Span("$" + fmt(rendTotal));
        rendimientoTotalSpan.getStyle().set("color","#34D399").set("font-size","1.4rem").set("font-weight","700").set("display","block");
        cardRend.add(lblRend, rendimientoTotalSpan);

        // Card monto total
        Div cardMonto = new Div();
        cardMonto.getStyle()
            .set("background","#0a2622").set("border","1px solid #0F766E55")
            .set("border-radius","12px").set("padding","14px 20px").set("flex","1 1 180px");
        Span lblMonto = new Span("Total invertido");
        lblMonto.getStyle().set("color","#A7F3D0").set("font-size","0.75rem").set("display","block");
        Span valMonto = new Span("$" + fmt(montoTotal));
        valMonto.getStyle().set("color","#0F766E").set("font-size","1.4rem").set("font-weight","700").set("display","block");
        cardMonto.add(lblMonto, valMonto);

        totalesRow.add(cardRend, cardMonto);

        // ── Botón ──
        Button btnAgregar = new Button("+ Nueva inversión", e -> abrirDialogo(null));
        styleBoton(btnAgregar);

        HorizontalLayout topRow = new HorizontalLayout(titulo, btnAgregar);
        topRow.setWidthFull();
        topRow.setAlignItems(FlexComponent.Alignment.CENTER);
        topRow.expand(titulo);

        // ── Grid ──
        grid = new Grid<>(Inversion.class, false);
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.getStyle()
            .set("background",        "#0a2622")
            .set("border-radius",     "14px")
            .set("border",            "1px solid #0F766E44")
            .set("--lumo-base-color", "#0a2622");

        grid.addColumn(Inversion::getTipo).setHeader("Tipo").setFlexGrow(1);
        grid.addColumn(inv -> "$" + fmt(inv.getMontoInvertido())).setHeader("Monto invertido").setFlexGrow(1);
        grid.addColumn(inv -> inv.getRendimientoEsperado() + "%").setHeader("Rendimiento %").setFlexGrow(1);
        grid.addColumn(inv -> "$" + fmt(inv.calcularRendimiento())).setHeader("Ganancia (RF6)").setFlexGrow(1);
        grid.addColumn(Inversion::getFechaInicio).setHeader("Fecha inicio").setFlexGrow(1);

        grid.addComponentColumn(inv -> {
            boolean activa = "ACTIVA".equals(inv.getEstado());
            Span badge = new Span(inv.getEstado());
            badge.getStyle()
                .set("background",   activa ? "#052e1c" : "#1e293b")
                .set("color",        activa ? "#34D399" : "#64748b")
                .set("padding",      "2px 10px")
                .set("border-radius","20px")
                .set("font-size",    "0.75rem")
                .set("font-weight",  "600");
            return badge;
        }).setHeader("Estado").setFlexGrow(0).setWidth("110px");

        grid.addComponentColumn(inv -> {
            Button cerrar = new Button("Cerrar", e -> {
                gestorInversiones.cerrarInversion(inv);
                recargarGrid(); actualizarRendimiento();
                ok("Inversión cerrada.", true);
            });
            cerrar.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            cerrar.getStyle().set("color", "#A7F3D0");
            cerrar.setEnabled("ACTIVA".equals(inv.getEstado()));

            Button eliminar = new Button(VaadinIcon.TRASH.create(), e -> confirmarEliminar(inv));
            eliminar.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            eliminar.getStyle().set("color", "#f43f5e");

            HorizontalLayout acc = new HorizontalLayout(cerrar, eliminar);
            acc.setSpacing(true);
            return acc;
        }).setHeader("Acciones").setFlexGrow(0).setWidth("160px");

        recargarGrid();
        add(topRow, desc, totalesRow, grid);
    }

    private void abrirDialogo(Inversion editar) {
        boolean esNueva = editar == null;
        Dialog dialogo = new Dialog();
        dialogo.setWidth("420px");
        styleDialog(dialogo);

        H3 tituloDialog = new H3(esNueva ? "Nueva inversión" : "Editar inversión");
        tituloDialog.getStyle().set("color","#34D399").set("margin","0 0 16px 0");

        ComboBox<String> tipoField = new ComboBox<>();
        tipoField.setLabel("Tipo de inversión");
        tipoField.setItems("Criptomonedas","Acciones","Fondos de inversión","Bonos","Ahorros a plazo","Bienes raíces","Otro");
        tipoField.setAllowCustomValue(false);
        tipoField.setWidthFull();
        if (!esNueva) tipoField.setValue(editar.getTipo());

        NumberField montoField = new NumberField("Monto a invertir ($)");
        montoField.setWidthFull(); montoField.setMin(0.01);
        montoField.setValue(esNueva ? 0.0 : editar.getMontoInvertido());
        styleField(montoField);

        NumberField rendField = new NumberField("Rendimiento esperado (%)");
        rendField.setWidthFull(); rendField.setMin(0); rendField.setMax(1000);
        rendField.setValue(esNueva ? 0.0 : editar.getRendimientoEsperado());
        styleField(rendField);

        DatePicker fechaField = new DatePicker("Fecha de inicio");
        fechaField.setWidthFull();
        fechaField.setValue(esNueva ? LocalDate.now() : editar.getFechaInicio());

        // Preview de ganancia en tiempo real
        Div previewCard = new Div();
        previewCard.getStyle()
            .set("background","#052e1c").set("border","1px solid #34D39944")
            .set("border-radius","10px").set("padding","12px 16px").set("margin-top","8px");
        Span previewLabel = new Span("Ganancia estimada: ");
        previewLabel.getStyle().set("color","#A7F3D0").set("font-size","0.85rem");
        Span previewValor = new Span("$0.00");
        previewValor.getStyle().set("color","#34D399").set("font-weight","700");
        previewCard.add(previewLabel, previewValor);

        Runnable actualizarPreview = () -> {
            Double m = montoField.getValue();
            Double r = rendField.getValue();
            if (m != null && r != null) previewValor.setText("$" + fmt(m * (r / 100.0)));
        };
        montoField.addValueChangeListener(e -> actualizarPreview.run());
        rendField.addValueChangeListener(e -> actualizarPreview.run());
        if (!esNueva) actualizarPreview.run();

        Button btnGuardar = new Button(esNueva ? "Registrar" : "Actualizar", e -> {
            String tipo    = tipoField.getValue();
            Double monto   = montoField.getValue();
            Double rend    = rendField.getValue();
            LocalDate fecha = fechaField.getValue();
            if (tipo == null || monto == null || rend == null || fecha == null) {
                ok("Completa todos los campos.", false); return;
            }
            if (esNueva) {
                gestorInversiones.registrar(tipo, monto, rend, fecha, sesion.getUsuarioActual());
            } else {
                editar.setTipo(tipo); editar.setMontoInvertido(monto);
                editar.setRendimientoEsperado(rend); editar.setFechaInicio(fecha);
                gestorInversiones.actualizar(editar);
            }
            ok(esNueva ? "✅ Inversión registrada." : "✅ Inversión actualizada.", true);
            dialogo.close();
            recargarGrid(); actualizarRendimiento();
        });
        btnGuardar.setWidthFull();
        styleBoton(btnGuardar);

        Button btnCancelar = new Button("Cancelar", e -> dialogo.close());
        btnCancelar.setWidthFull();
        btnCancelar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btnCancelar.getStyle().set("color","#A7F3D0");

        VerticalLayout content = new VerticalLayout(
                tituloDialog, tipoField, montoField, rendField, fechaField, previewCard, btnGuardar, btnCancelar);
        content.setPadding(true);
        dialogo.add(content);
        dialogo.open();
    }

    private void confirmarEliminar(Inversion inv) {
        ConfirmDialog c = new ConfirmDialog();
        c.setHeader("Eliminar inversión");
        c.setText("¿Eliminar la inversión en " + inv.getTipo() + "?");
        c.setCancelable(true); c.setConfirmText("Eliminar"); c.setConfirmButtonTheme("error primary");
        c.addConfirmListener(e -> {
            gestorInversiones.eliminar(inv.getIdInversion());
            recargarGrid(); actualizarRendimiento();
            ok("Inversión eliminada.", false);
        });
        c.open();
    }

    private void recargarGrid() {
        grid.setItems(gestorInversiones.listarPorUsuario(sesion.getUsuarioActual()));
    }

    private void actualizarRendimiento() {
        rendimientoTotalSpan.setText("$" + fmt(gestorInversiones.rendimientoTotalActivo(sesion.getUsuarioActual())));
    }

    private void styleBoton(Button btn) {
        btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btn.getStyle()
            .set("background","linear-gradient(135deg, #0F766E, #34D399)")
            .set("color","#052E2B").set("border-radius","10px").set("font-weight","700");
    }

    private void styleField(com.vaadin.flow.component.Component field) {
        field.getElement().getStyle()
            .set("--vaadin-input-field-background",           "#0d3530")
            .set("--vaadin-input-field-border-color",         "#0F766E")
            .set("--vaadin-input-field-focused-border-color", "#34D399")
            .set("--vaadin-input-field-label-color",          "#A7F3D0")
            .set("--vaadin-input-field-value-color",          "#ECFDF5");
    }

    private void styleDialog(Dialog d) {
        d.getElement().getStyle()
            .set("background","#0a2622").set("border","1px solid #0F766E").set("border-radius","16px");
    }

    private void ok(String msg, boolean success) {
        Notification n = Notification.show(msg, 3000, Notification.Position.BOTTOM_CENTER);
        n.addThemeVariants(success ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
    }

    private String fmt(double v) { return String.format("%.2f", v); }
}
