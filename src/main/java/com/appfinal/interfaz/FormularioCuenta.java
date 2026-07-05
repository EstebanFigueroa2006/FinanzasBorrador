package com.appfinal.interfaz;

import com.appfinal.modelo.CuentaBancaria;
import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.GestorCuentas;
import com.appfinal.negocio.SesionUsuario;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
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

import java.util.List;

@Route(value = "cuentas", layout = MainLayout.class)
@PageTitle("Cuentas · FinanzApp")
public class FormularioCuenta extends VerticalLayout implements BeforeEnterObserver {

    private final GestorCuentas gestorCuentas;
    private final SesionUsuario sesion;
    private Grid<CuentaBancaria> grid;
    private Span saldoTotalSpan;

    @Autowired
    public FormularioCuenta(GestorCuentas gestorCuentas, SesionUsuario sesion) {
        this.gestorCuentas = gestorCuentas;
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

        H2 titulo = new H2("💳 Cuentas bancarias");
        titulo.getStyle().set("color", "#ECFDF5").set("margin", "0");

        Paragraph desc = new Paragraph("RF1: Registra tus cuentas · RF2: Saldo total consolidado");
        desc.getStyle().set("color", "#A7F3D0").set("margin", "0 0 16px 0").set("font-size", "0.85rem");

        // ── Saldo total card (RF2) ──
        double saldoTotal = gestorCuentas.calcularSaldoTotal(usuario);
        Div saldoCard = new Div();
        saldoCard.getStyle()
            .set("background",          "#0a2622")
            .set("border",              "1px solid #0F766E")
            .set("border-radius",       "14px")
            .set("padding",             "20px 28px")
            .set("margin-bottom",       "20px")
            .set("display",             "flex")
            .set("justify-content",     "space-between")
            .set("align-items",         "center");

        Span saldoLabel = new Span("Saldo total consolidado (RF2)");
        saldoLabel.getStyle().set("color", "#A7F3D0").set("font-size", "0.9rem");

        saldoTotalSpan = new Span("$" + fmt(saldoTotal));
        saldoTotalSpan.getStyle().set("color", "#34D399").set("font-size", "2rem").set("font-weight", "700");

        saldoCard.add(saldoLabel, saldoTotalSpan);

        // ── Botón agregar ──
        Button btnAgregar = new Button("+ Nueva cuenta", e -> abrirDialogo(null));
        styleBoton(btnAgregar);

        HorizontalLayout topRow = new HorizontalLayout(titulo, btnAgregar);
        topRow.setWidthFull();
        topRow.setAlignItems(FlexComponent.Alignment.CENTER);
        topRow.expand(titulo);

        // ── Grid ──
        grid = new Grid<>(CuentaBancaria.class, false);
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER, GridVariant.LUMO_ROW_STRIPES);
        grid.getStyle()
            .set("background",        "#0a2622")
            .set("border-radius",     "14px")
            .set("border",            "1px solid #0F766E44")
            .set("--lumo-base-color", "#0a2622");

        grid.addColumn(CuentaBancaria::getBanco).setHeader("Banco").setFlexGrow(2);
        grid.addColumn(CuentaBancaria::getTipoCuenta).setHeader("Tipo").setFlexGrow(1);
        grid.addColumn(c -> "$" + fmt(c.getSaldo())).setHeader("Saldo").setFlexGrow(1);
        grid.addColumn(c -> c.isActiva() ? "✅ Activa" : "❌ Inactiva").setHeader("Estado").setFlexGrow(1);

        grid.addComponentColumn(cuenta -> {
            Button editar = new Button(VaadinIcon.EDIT.create(), e -> abrirDialogo(cuenta));
            editar.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            editar.getStyle().set("color", "#34D399");

            Button eliminar = new Button(VaadinIcon.TRASH.create(), e -> confirmarEliminar(cuenta));
            eliminar.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
            eliminar.getStyle().set("color", "#f43f5e");

            HorizontalLayout acc = new HorizontalLayout(editar, eliminar);
            acc.setSpacing(true);
            return acc;
        }).setHeader("Acciones").setFlexGrow(0).setWidth("120px");

        recargarGrid();
        add(topRow, desc, saldoCard, grid);
    }

    private void abrirDialogo(CuentaBancaria cuentaEditar) {
        boolean esNueva = cuentaEditar == null;
        Dialog dialogo = new Dialog();
        dialogo.setWidth("400px");
        styleDialog(dialogo);

        H3 tituloDialog = new H3(esNueva ? "Nueva cuenta" : "Editar cuenta");
        tituloDialog.getStyle().set("color", "#34D399").set("margin", "0 0 16px 0");

        TextField bancoField = new TextField("Banco");
        bancoField.setWidthFull();
        bancoField.setPlaceholder("Ej: Banco Pichincha");
        if (!esNueva) bancoField.setValue(cuentaEditar.getBanco());
        styleField(bancoField);

        ComboBox<String> tipoField = new ComboBox<>();
        tipoField.setLabel("Tipo de cuenta");
        tipoField.setItems("Corriente", "Ahorros", "Inversión", "Digital");
        tipoField.setAllowCustomValue(false);
        tipoField.setWidthFull();
        if (!esNueva) tipoField.setValue(cuentaEditar.getTipoCuenta());

        NumberField saldoField = new NumberField("Saldo ($)");
        saldoField.setWidthFull();
        saldoField.setMin(0);
        saldoField.setValue(esNueva ? 0.0 : cuentaEditar.getSaldo());
        styleField(saldoField);

        Button btnGuardar = new Button(esNueva ? "Guardar" : "Actualizar", e -> {
            String banco = bancoField.getValue().trim();
            String tipo  = tipoField.getValue();
            Double saldo = saldoField.getValue();
            if (banco.isEmpty() || tipo == null || saldo == null) {
                ok("Completa todos los campos.", false); return;
            }
            if (esNueva) {
                gestorCuentas.registrarCuenta(banco, tipo, saldo, sesion.getUsuarioActual());
            } else {
                cuentaEditar.setBanco(banco);
                cuentaEditar.setTipoCuenta(tipo);
                cuentaEditar.setSaldo(saldo);
                gestorCuentas.actualizar(cuentaEditar);
            }
            ok(esNueva ? "✅ Cuenta registrada." : "✅ Cuenta actualizada.", true);
            dialogo.close();
            recargarGrid();
            actualizarSaldoTotal();
        });
        btnGuardar.setWidthFull();
        styleBoton(btnGuardar);

        Button btnCancelar = new Button("Cancelar", e -> dialogo.close());
        btnCancelar.setWidthFull();
        btnCancelar.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        btnCancelar.getStyle().set("color", "#A7F3D0");

        VerticalLayout content = new VerticalLayout(tituloDialog, bancoField, tipoField, saldoField, btnGuardar, btnCancelar);
        content.setSpacing(true);
        content.setPadding(true);
        dialogo.add(content);
        dialogo.open();
    }

    private void confirmarEliminar(CuentaBancaria cuenta) {
        ConfirmDialog c = new ConfirmDialog();
        c.setHeader("Eliminar cuenta");
        c.setText("¿Eliminar la cuenta de " + cuenta.getBanco() + "?");
        c.setCancelable(true);
        c.setConfirmText("Eliminar");
        c.setConfirmButtonTheme("error primary");
        c.addConfirmListener(e -> {
            gestorCuentas.eliminarCuenta(cuenta.getIdCuenta());
            recargarGrid();
            actualizarSaldoTotal();
            ok("Cuenta eliminada.", false);
        });
        c.open();
    }

    private void recargarGrid() {
        grid.setItems(gestorCuentas.listarCuentas(sesion.getUsuarioActual()));
    }

    private void actualizarSaldoTotal() {
        saldoTotalSpan.setText("$" + fmt(gestorCuentas.calcularSaldoTotal(sesion.getUsuarioActual())));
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
            .set("background",    "#0a2622")
            .set("border",        "1px solid #0F766E")
            .set("border-radius", "16px");
    }

    private void ok(String msg, boolean success) {
        Notification n = Notification.show(msg, 3000, Notification.Position.BOTTOM_CENTER);
        n.addThemeVariants(success ? NotificationVariant.LUMO_SUCCESS : NotificationVariant.LUMO_ERROR);
    }

    private String fmt(double v) { return String.format("%.2f", v); }
}
