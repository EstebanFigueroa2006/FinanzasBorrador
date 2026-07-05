package com.appfinal.interfaz;

import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.GestorTransacciones;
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
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Route(value = "transacciones", layout = MainLayout.class)
@PageTitle("Transacciones · FinanzApp")
public class FormularioTransaccion extends VerticalLayout implements BeforeEnterObserver {

    private final GestorTransacciones gestorTransacciones;
    private final SesionUsuario sesion;
    private Grid<Transaccion> grid;
    private FlexLayout resumenCategorias;

    @Autowired
    public FormularioTransaccion(GestorTransacciones gestorTransacciones, SesionUsuario sesion) {
        this.gestorTransacciones = gestorTransacciones;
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

        H2 titulo = new H2("💸 Transacciones");
        titulo.getStyle().set("color", "#ECFDF5").set("margin", "0");

        Paragraph desc = new Paragraph("RF3: Registra gastos e ingresos · RF4: Clasificación automática por categoría");
        desc.getStyle().set("color", "#A7F3D0").set("margin", "0 0 16px 0").set("font-size", "0.85rem");

        // ── Totales ──
        double totalIngresos = gestorTransacciones.totalIngresos(usuario);
        double totalGastos   = gestorTransacciones.totalGastos(usuario);
        double balance       = totalIngresos - totalGastos;

        FlexLayout totalesRow = new FlexLayout();
        totalesRow.setWidthFull();
        totalesRow.getStyle().set("display","flex").set("gap","12px").set("margin-bottom","20px").set("flex-wrap","wrap");

        totalesRow.add(
            miniCard("Total ingresos", "$" + fmt(totalIngresos), "#34D399",  "#0a2e27"),
            miniCard("Total gastos",   "$" + fmt(totalGastos),   "#f43f5e",  "#4c0519"),
            miniCard("Balance",        "$" + fmt(balance),
                     balance >= 0 ? "#34D399" : "#f43f5e",
                     balance >= 0 ? "#0a2e27" : "#4c0519")
        );

        // ── Botón ──
        Button btnAgregar = new Button("+ Registrar", e -> abrirDialogo(null));
        styleBoton(btnAgregar);

        HorizontalLayout topRow = new HorizontalLayout(titulo, btnAgregar);
        topRow.setWidthFull();
        topRow.setAlignItems(FlexComponent.Alignment.CENTER);
        topRow.expand(titulo);

        // ── Grid ──
        grid = new Grid<>(Transaccion.class, false);
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.getStyle()
            .set("background",        "#0a2622")
            .set("border-radius",     "14px")
            .set("border",            "1px solid #0F766E44")
            .set("--lumo-base-color", "#0a2622")
            .set("margin-bottom",     "24px");

        grid.addComponentColumn(t -> {
            boolean esGasto = "GASTO".equals(t.getTipo());
            Span badge = new Span(t.getTipo());
            badge.getStyle()
                .set("background",   esGasto ? "#4c0519"  : "#052e1c")
                .set("color",        esGasto ? "#f43f5e"  : "#34D399")
                .set("padding",      "2px 10px")
                .set("border-radius","20px")
                .set("font-size",    "0.75rem")
                .set("font-weight",  "600");
            return badge;
        }).setHeader("Tipo").setFlexGrow(0).setWidth("110px");

        grid.addColumn(Transaccion::getCategoria).setHeader("Categoría").setFlexGrow(1);
        grid.addColumn(Transaccion::getDescripcion).setHeader("Descripción").setFlexGrow(2);
        grid.addColumn(t -> "$" + fmt(t.getMonto())).setHeader("Monto").setFlexGrow(1);
        grid.addColumn(t -> t.getFecha() != null
                ? t.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "")
            .setHeader("Fecha").setFlexGrow(1);

        grid.addComponentColumn(t -> {
            Button eliminar = new Button(VaadinIcon.TRASH.create(), e -> confirmarEliminar(t));
            eliminar.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            eliminar.getStyle().set("color", "#f43f5e");
            return eliminar;
        }).setHeader("").setFlexGrow(0).setWidth("60px");

        // ── RF4: Categorías ──
        H3 tituloCat = new H3("📊 Gastos por categoría (RF4)");
        tituloCat.getStyle().set("color","#34D399").set("margin","0 0 12px 0").set("font-size","1rem").set("font-weight","600");

        resumenCategorias = new FlexLayout();
        resumenCategorias.setWidthFull();
        resumenCategorias.getStyle().set("display","flex").set("flex-wrap","wrap").set("gap","10px");

        recargarGrid();
        recargarCategorias();

        add(topRow, desc, totalesRow, grid, tituloCat, resumenCategorias);
    }

    private void abrirDialogo(Transaccion editar) {
        boolean esNueva = editar == null;
        Dialog dialogo = new Dialog();
        dialogo.setWidth("420px");
        styleDialog(dialogo);

        H3 tituloDialog = new H3(esNueva ? "Registrar movimiento" : "Editar movimiento");
        tituloDialog.getStyle().set("color","#34D399").set("margin","0 0 16px 0");

        ComboBox<String> tipoField = new ComboBox<>();
        tipoField.setLabel("Tipo");
        tipoField.setItems("GASTO", "INGRESO");
        tipoField.setAllowCustomValue(false);
        tipoField.setWidthFull();
        if (!esNueva) tipoField.setValue(editar.getTipo());

        ComboBox<String> categoriaField = new ComboBox<>();
        categoriaField.setLabel("Categoría");
        categoriaField.setItems(
                "Alimentación", "Transporte", "Educación", "Salud", "Entretenimiento",
                "Servicios", "Ropa", "Tecnología", "Arriendo", "Salario", "Freelance", "Inversión", "Otros"
        );
        categoriaField.setAllowCustomValue(false);

        categoriaField.setWidthFull();
        if (!esNueva) categoriaField.setValue(editar.getCategoria());

        NumberField montoField = new NumberField("Monto ($)");
        montoField.setWidthFull();
        montoField.setMin(0.01);
        montoField.setValue(esNueva ? 0.0 : editar.getMonto());
        styleField(montoField);

        DatePicker fechaField = new DatePicker("Fecha");
        fechaField.setWidthFull();
        fechaField.setValue(esNueva ? LocalDate.now() : editar.getFecha());

        TextField descripcionField = new TextField("Descripción (opcional)");
        descripcionField.setWidthFull();
        if (!esNueva && editar.getDescripcion() != null) descripcionField.setValue(editar.getDescripcion());
        styleField(descripcionField);

        Button btnGuardar = new Button(esNueva ? "Registrar" : "Actualizar", e -> {
            String tipo      = tipoField.getValue();
            String categoria = categoriaField.getValue();
            Double monto     = montoField.getValue();
            LocalDate fecha  = fechaField.getValue();
            if (tipo == null || categoria == null || monto == null || fecha == null) {
                ok("Completa los campos obligatorios.", false); return;
            }
            if (esNueva) {
                gestorTransacciones.registrar(tipo, monto, categoria, fecha,
                        descripcionField.getValue(), sesion.getUsuarioActual());
            } else {
                editar.setTipo(tipo); editar.setCategoria(categoria);
                editar.setMonto(monto); editar.setFecha(fecha);
                editar.setDescripcion(descripcionField.getValue());
                gestorTransacciones.actualizar(editar);
            }
            ok(esNueva ? "✅ Movimiento registrado." : "✅ Movimiento actualizado.", true);
            dialogo.close();
            recargarGrid();
            recargarCategorias();
        });
        btnGuardar.setWidthFull();
        styleBoton(btnGuardar);

        Button btnCancelar = new Button("Cancelar", e -> dialogo.close());
        btnCancelar.setWidthFull();
        btnCancelar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btnCancelar.getStyle().set("color","#A7F3D0");

        VerticalLayout content = new VerticalLayout(
                tituloDialog, tipoField, categoriaField, montoField, fechaField, descripcionField,
                btnGuardar, btnCancelar);
        content.setPadding(true);
        dialogo.add(content);
        dialogo.open();
    }

    private void confirmarEliminar(Transaccion t) {
        ConfirmDialog c = new ConfirmDialog();
        c.setHeader("Eliminar movimiento");
        c.setText("¿Eliminar este " + t.getTipo().toLowerCase() + " de $" + fmt(t.getMonto()) + "?");
        c.setCancelable(true);
        c.setConfirmText("Eliminar");
        c.setConfirmButtonTheme("error primary");
        c.addConfirmListener(e -> {
            gestorTransacciones.eliminar(t.getIdTransaccion());
            recargarGrid();
            recargarCategorias();
            ok("Movimiento eliminado.", false);
        });
        c.open();
    }

    private void recargarGrid() {
        grid.setItems(gestorTransacciones.listarPorUsuario(sesion.getUsuarioActual()));
    }

    private void recargarCategorias() {
        resumenCategorias.removeAll();
        Map<String, Double> porCategoria = gestorTransacciones.clasificarGastosPorCategoria(sesion.getUsuarioActual());
        if (porCategoria.isEmpty()) {
            Span vacio = new Span("Sin gastos clasificados aún.");
            vacio.getStyle().set("color","#A7F3D0").set("opacity","0.5").set("font-size","0.85rem");
            resumenCategorias.add(vacio);
        } else {
            porCategoria.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    Div cat = new Div();
                    cat.getStyle()
                        .set("background",    "#0a2622")
                        .set("border",        "1px solid #f43f5e44")
                        .set("border-radius", "10px")
                        .set("padding",       "10px 16px");
                    Span nombre = new Span(entry.getKey());
                    nombre.getStyle().set("color","#A7F3D0").set("font-size","0.78rem").set("display","block");
                    Span valor = new Span("$" + fmt(entry.getValue()));
                    valor.getStyle().set("color","#f43f5e").set("font-size","1rem").set("font-weight","600").set("display","block");
                    cat.add(nombre, valor);
                    resumenCategorias.add(cat);
                });
        }
    }

    private Div miniCard(String titulo, String valor, String color, String bg) {
        Div card = new Div();
        card.getStyle()
            .set("background",    bg)
            .set("border",        "1px solid " + color + "44")
            .set("border-radius", "12px")
            .set("padding",       "14px 20px")
            .set("flex",          "1 1 140px");
        Span lbl = new Span(titulo);
        lbl.getStyle().set("color","#A7F3D0").set("font-size","0.75rem").set("display","block");
        Span val = new Span(valor);
        val.getStyle().set("color", color).set("font-size","1.2rem").set("font-weight","700").set("display","block");
        card.add(lbl, val);
        return card;
    }

    private void styleBoton(Button btn) {
        btn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btn.getStyle()
            .set("background",    "linear-gradient(135deg, #0F766E, #34D399)")
            .set("color",         "#052E2B")
            .set("border-radius", "10px")
            .set("font-weight",   "700");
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
