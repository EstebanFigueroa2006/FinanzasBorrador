package com.appfinal.interfaz;

import com.appfinal.modelo.CuentaBancaria;
import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.*;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard · FinanzApp")
public class DashboardView extends VerticalLayout implements BeforeEnterObserver {

    private final SesionUsuario sesion;
    private final GestorCuentas gestorCuentas;
    private final GestorTransacciones gestorTransacciones;
    private final GestorInversiones gestorInversiones;

    @Autowired
    public DashboardView(SesionUsuario sesion, GestorCuentas gestorCuentas,
                         GestorTransacciones gestorTransacciones, GestorInversiones gestorInversiones) {
        this.sesion = sesion;
        this.gestorCuentas = gestorCuentas;
        this.gestorTransacciones = gestorTransacciones;
        this.gestorInversiones = gestorInversiones;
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
        getStyle().set("background", "#052E2B").set("min-height", "100vh");

        Usuario usuario = sesion.getUsuarioActual();

        H2 greeting = new H2("Hola, " + usuario.getNombre() + " 👋");
        greeting.getStyle().set("color", "#ECFDF5").set("margin", "0 0 4px 0").set("font-size", "1.6rem");

        Paragraph subGreet = new Paragraph("Resumen de tu situación financiera actual.");
        subGreet.getStyle().set("color", "#A7F3D0").set("margin", "0 0 24px 0").set("font-size", "0.9rem");

        add(greeting, subGreet);

        // ── KPI cards ──
        double saldoTotal    = gestorCuentas.calcularSaldoTotal(usuario);
        double totalIngresos = gestorTransacciones.totalIngresos(usuario);
        double totalGastos   = gestorTransacciones.totalGastos(usuario);
        double rendimiento   = gestorInversiones.rendimientoTotalActivo(usuario);
        double balance       = totalIngresos - totalGastos;

        FlexLayout kpiRow = new FlexLayout();
        kpiRow.setWidthFull();
        kpiRow.getStyle().set("display","flex").set("flex-wrap","wrap").set("gap","14px").set("margin-bottom","24px");

        kpiRow.add(
            kpiCard("💳 Saldo total",      "$" + fmt(saldoTotal),    "#34D399", "#0a2e27"),
            kpiCard("📈 Ingresos",         "$" + fmt(totalIngresos), "#34D399", "#0a2e27"),
            kpiCard("📉 Gastos",           "$" + fmt(totalGastos),   balance >= 0 ? "#34D399" : "#f43f5e",
                                                                      balance >= 0 ? "#0a2e27" : "#4c0519"),
            kpiCard("💹 Rendimiento",      "$" + fmt(rendimiento),   "#A7F3D0", "#0f3830")
        );

        add(kpiRow);

        // ── Últimas transacciones ──
        H3 tituloMovs = new H3("Últimos movimientos");
        tituloMovs.getStyle().set("color","#34D399").set("margin","0 0 12px 0").set("font-size","1rem").set("font-weight","600");

        List<Transaccion> transacciones = gestorTransacciones.listarPorUsuario(usuario);

        VerticalLayout listaMovs = new VerticalLayout();
        listaMovs.setPadding(false);
        listaMovs.setSpacing(false);
        listaMovs.getStyle()
            .set("background",    "#0a2622")
            .set("border-radius", "14px")
            .set("border",        "1px solid #0F766E55")
            .set("padding",       "8px 0")
            .set("margin-bottom", "24px");

        if (transacciones.isEmpty()) {
            Paragraph vacio = new Paragraph("Sin movimientos. Ve a Transacciones para agregar.");
            vacio.getStyle().set("color","#A7F3D0").set("opacity","0.6").set("text-align","center").set("padding","24px 16px");
            listaMovs.add(vacio);
        } else {
            int desde = Math.max(0, transacciones.size() - 8);
            for (int i = transacciones.size() - 1; i >= desde; i--) {
                listaMovs.add(filaTransaccion(transacciones.get(i)));
            }
        }

        add(tituloMovs, listaMovs);

        // ── Mis cuentas ──
        H3 tituloCuentas = new H3("Mis cuentas");
        tituloCuentas.getStyle().set("color","#34D399").set("margin","0 0 12px 0").set("font-size","1rem").set("font-weight","600");

        List<CuentaBancaria> cuentas = gestorCuentas.listarCuentasActivas(usuario);
        FlexLayout gridCuentas = new FlexLayout();
        gridCuentas.setWidthFull();
        gridCuentas.getStyle().set("display","flex").set("flex-wrap","wrap").set("gap","12px");

        if (cuentas.isEmpty()) {
            Paragraph vacio = new Paragraph("Sin cuentas. Ve a Cuentas para agregar.");
            vacio.getStyle().set("color","#A7F3D0").set("opacity","0.6");
            gridCuentas.add(vacio);
        } else {
            cuentas.forEach(c -> gridCuentas.add(cuentaCard(c)));
        }

        add(tituloCuentas, gridCuentas);
    }

    private Div kpiCard(String titulo, String valor, String colorValor, String bg) {
        Div card = new Div();
        card.getStyle()
            .set("background",    bg)
            .set("border",        "1px solid #0F766E55")
            .set("border-radius", "14px")
            .set("padding",       "20px 24px")
            .set("flex",          "1 1 200px")
            .set("min-width",     "180px");

        Span lbl = new Span(titulo);
        lbl.getStyle().set("color","#A7F3D0").set("font-size","0.8rem").set("display","block").set("margin-bottom","8px");

        Span val = new Span(valor);
        val.getStyle().set("color", colorValor).set("font-size","1.6rem").set("font-weight","700").set("display","block");

        card.add(lbl, val);
        return card;
    }

    private Div filaTransaccion(Transaccion t) {
        boolean esGasto = "GASTO".equals(t.getTipo());
        Div fila = new Div();
        fila.getStyle()
            .set("display","flex").set("justify-content","space-between").set("align-items","center")
            .set("padding","12px 20px")
            .set("border-bottom","1px solid #0F766E22");

        String icon = esGasto ? "🔴" : "🟢";
        Span left = new Span(icon + " " + t.getCategoria()
            + (t.getDescripcion() != null && !t.getDescripcion().isEmpty() ? " · " + t.getDescripcion() : ""));
        left.getStyle().set("color","#ECFDF5").set("font-size","0.88rem");

        Span fecha = new Span(t.getFecha() != null ? t.getFecha().format(DateTimeFormatter.ofPattern("dd/MM")) : "");
        fecha.getStyle().set("color","#A7F3D0").set("opacity","0.6").set("font-size","0.78rem");

        String signo      = esGasto ? "-" : "+";
        String colorMonto = esGasto ? "#f43f5e" : "#34D399";
        Span monto = new Span(signo + "$" + fmt(t.getMonto()));
        monto.getStyle().set("color", colorMonto).set("font-weight","600").set("font-size","0.9rem");

        Div right = new Div(fecha, monto);
        right.getStyle().set("display","flex").set("gap","12px").set("align-items","center");

        fila.add(left, right);
        return fila;
    }

    private Div cuentaCard(CuentaBancaria c) {
        Div card = new Div();
        card.getStyle()
            .set("background",    "#0a2622")
            .set("border",        "1px solid #0F766E55")
            .set("border-radius", "12px")
            .set("padding",       "16px 20px")
            .set("min-width",     "200px")
            .set("flex",          "1 1 200px");

        Span banco = new Span("🏦 " + c.getBanco());
        banco.getStyle().set("color","#A7F3D0").set("font-size","0.8rem").set("display","block");

        Span tipo = new Span(c.getTipoCuenta());
        tipo.getStyle().set("color","#A7F3D0").set("opacity","0.6").set("font-size","0.75rem").set("display","block").set("margin-top","2px");

        Span saldo = new Span("$" + fmt(c.getSaldo()));
        saldo.getStyle().set("color","#34D399").set("font-size","1.3rem").set("font-weight","700").set("display","block").set("margin-top","8px");

        card.add(banco, tipo, saldo);
        return card;
    }

    private String fmt(double v) { return String.format("%.2f", v); }
}
