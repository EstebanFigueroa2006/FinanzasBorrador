package com.appfinal.interfaz;

import com.appfinal.modelo.ReporteFinanciero;
import com.appfinal.modelo.Transaccion;
import com.appfinal.modelo.Usuario;
import com.appfinal.negocio.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Route(value = "reporte", layout = MainLayout.class)
@PageTitle("Reporte · FinanzApp")
public class VistaReporte extends VerticalLayout implements BeforeEnterObserver {

    private final GestorReportes gestorReportes;
    private final GestorTransacciones gestorTransacciones;
    private final GestorCuentas gestorCuentas;
    private final GestorInversiones gestorInversiones;
    private final SesionUsuario sesion;

    @Autowired
    public VistaReporte(GestorReportes gestorReportes, GestorTransacciones gestorTransacciones,
                        GestorCuentas gestorCuentas, GestorInversiones gestorInversiones,
                        SesionUsuario sesion) {
        this.gestorReportes      = gestorReportes;
        this.gestorTransacciones = gestorTransacciones;
        this.gestorCuentas       = gestorCuentas;
        this.gestorInversiones   = gestorInversiones;
        this.sesion              = sesion;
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

        H2 titulo = new H2("📊 Reporte financiero");
        titulo.getStyle().set("color", "#ECFDF5").set("margin", "0");

        Paragraph desc = new Paragraph("RF7: Resumen de situación financiera · RF8: Recomendaciones personalizadas");
        desc.getStyle().set("color", "#A7F3D0").set("margin", "0 0 16px 0").set("font-size", "0.85rem");

        // ── Botones de acción ──
        Button btnGenerar = new Button("📋 Generar reporte", e -> {
            gestorReportes.generarReporte(usuario);
            Notification n = Notification.show("✅ Reporte generado y guardado.", 3000, Notification.Position.BOTTOM_CENTER);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            buildUI();
        });
        btnGenerar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnGenerar.getStyle()
            .set("background",    "linear-gradient(135deg, #0F766E, #34D399)")
            .set("color",         "#052E2B")
            .set("border-radius", "10px")
            .set("font-weight",   "700");

        // Botón descargar CSV — genera el archivo al hacer clic
        Anchor csvLink = crearBotonCSV(usuario);

        HorizontalLayout botones = new HorizontalLayout(btnGenerar, csvLink);
        botones.setSpacing(true);
        botones.getStyle().set("margin-bottom", "20px");

        add(titulo, desc, botones);

        // ── RF7: Situación financiera ──
        double ingresos     = gestorTransacciones.totalIngresos(usuario);
        double gastos       = gestorTransacciones.totalGastos(usuario);
        double saldoNeto    = ingresos - gastos;
        double saldoCuentas = gestorCuentas.calcularSaldoTotal(usuario);
        double rendimiento  = gestorInversiones.rendimientoTotalActivo(usuario);
        double patrimonio   = saldoCuentas + rendimiento;

        H3 tituloResumen = new H3("Situación financiera actual (RF7)");
        tituloResumen.getStyle().set("color","#34D399").set("margin","0 0 12px 0").set("font-size","1rem").set("font-weight","600");

        Div resumenCard = new Div();
        resumenCard.getStyle()
            .set("background","#0a2622").set("border-radius","16px")
            .set("border","1px solid #0F766E55").set("padding","24px").set("margin-bottom","24px");

        FlexLayout resumenGrid = new FlexLayout();
        resumenGrid.setWidthFull();
        resumenGrid.getStyle().set("display","flex").set("flex-wrap","wrap").set("gap","16px").set("margin-bottom","20px");

        resumenGrid.add(
            kpiItem("Total ingresos",         "$" + fmt(ingresos),    "#34D399"),
            kpiItem("Total gastos",            "$" + fmt(gastos),     "#f43f5e"),
            kpiItem("Saldo neto",              "$" + fmt(saldoNeto),  saldoNeto   >= 0 ? "#34D399" : "#f43f5e"),
            kpiItem("Saldo en cuentas",        "$" + fmt(saldoCuentas), "#A7F3D0"),
            kpiItem("Rendimiento inversiones", "$" + fmt(rendimiento), "#34D399"),
            kpiItem("Patrimonio estimado",     "$" + fmt(patrimonio), patrimonio  >= 0 ? "#34D399" : "#f43f5e")
        );
        resumenCard.add(resumenGrid);

        // Barra visual gastos/ingresos
        if (ingresos > 0) {
            double pct        = Math.min(gastos / ingresos * 100, 100);
            String colorBarra = pct > 90 ? "#f43f5e" : pct > 70 ? "#f59e0b" : "#34D399";

            Span barraLabel = new Span(String.format("Gastos vs. Ingresos: %.1f%%", pct));
            barraLabel.getStyle().set("color","#A7F3D0").set("font-size","0.82rem").set("display","block").set("margin-bottom","6px");

            Div barraFondo = new Div();
            barraFondo.getStyle()
                .set("background","#052E2B").set("border-radius","99px").set("height","10px").set("width","100%");

            Div barraRelleno = new Div();
            barraRelleno.getStyle()
                .set("background",colorBarra).set("border-radius","99px")
                .set("height","10px").set("width",String.format("%.1f%%", pct));

            barraFondo.add(barraRelleno);
            resumenCard.add(barraLabel, barraFondo);
        }

        // Desglose por categoría
        Map<String, Double> categorias = gestorTransacciones.clasificarGastosPorCategoria(usuario);
        if (!categorias.isEmpty()) {
            H4 titCat = new H4("Desglose de gastos por categoría");
            titCat.getStyle().set("color","#A7F3D0").set("margin","16px 0 8px 0").set("font-size","0.85rem");
            resumenCard.add(titCat);

            FlexLayout catGrid = new FlexLayout();
            catGrid.setWidthFull();
            catGrid.getStyle().set("display","flex").set("flex-wrap","wrap").set("gap","8px");

            categorias.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    Div cat = new Div();
                    cat.getStyle()
                        .set("background","#052E2B").set("border","1px solid #f43f5e44")
                        .set("border-radius","8px").set("padding","8px 14px");
                    Span n = new Span(entry.getKey());
                    n.getStyle().set("color","#A7F3D0").set("font-size","0.72rem").set("display","block");
                    Span v = new Span("$" + fmt(entry.getValue()));
                    v.getStyle().set("color","#f43f5e").set("font-size","0.9rem").set("font-weight","700").set("display","block");
                    cat.add(n, v);
                    catGrid.add(cat);
                });
            resumenCard.add(catGrid);
        }

        add(tituloResumen, resumenCard);

        // ── RF8: Recomendaciones ──
        H3 tituloRecs = new H3("💡 Recomendaciones personalizadas (RF8)");
        tituloRecs.getStyle().set("color","#34D399").set("margin","0 0 12px 0").set("font-size","1rem").set("font-weight","600");

        VerticalLayout listaRecs = new VerticalLayout();
        listaRecs.setPadding(false);
        listaRecs.setSpacing(true);

        gestorReportes.generarRecomendaciones(usuario).forEach(rec -> {
            Div recCard = new Div();
            recCard.getStyle()
                .set("background","#0a2622").set("border-left","4px solid #34D399")
                .set("border-radius","0 10px 10px 0").set("padding","14px 18px");
            Span texto = new Span(rec);
            texto.getStyle().set("color","#ECFDF5").set("font-size","0.9rem");
            recCard.add(texto);
            listaRecs.add(recCard);
        });

        add(tituloRecs, listaRecs);

        // ── Historial de reportes guardados ──
        List<ReporteFinanciero> historial = gestorReportes.historialReportes(usuario);
        if (!historial.isEmpty()) {
            H3 tituloHist = new H3("📁 Historial de reportes guardados");
            tituloHist.getStyle().set("color","#34D399").set("margin","24px 0 12px 0").set("font-size","1rem").set("font-weight","600");

            VerticalLayout listaHist = new VerticalLayout();
            listaHist.setPadding(false);
            listaHist.setSpacing(false);
            listaHist.getStyle()
                .set("background","#0a2622").set("border-radius","12px")
                .set("border","1px solid #0F766E44").set("padding","8px 0");

            for (int i = historial.size() - 1; i >= 0; i--) {
                ReporteFinanciero r = historial.get(i);
                boolean positivo = r.getSaldeNeto() >= 0;

                Div fila = new Div();
                fila.getStyle()
                    .set("display","flex").set("justify-content","space-between").set("align-items","center")
                    .set("padding","12px 20px").set("border-bottom","1px solid #0F766E22");

                Span periodo = new Span("📅 " + r.getPeriodo());
                periodo.getStyle().set("color","#A7F3D0").set("font-size","0.85rem");

                Div stats = new Div();
                stats.getStyle().set("display","flex").set("gap","16px");

                Span ing = new Span("↑ $" + fmt(r.getTotalIngresos()));
                ing.getStyle().set("color","#34D399").set("font-size","0.82rem");

                Span gas = new Span("↓ $" + fmt(r.getTotalGastos()));
                gas.getStyle().set("color","#f43f5e").set("font-size","0.82rem");

                Span net = new Span("= $" + fmt(r.getSaldeNeto()));
                net.getStyle().set("color", positivo ? "#34D399" : "#f43f5e").set("font-size","0.82rem").set("font-weight","600");

                stats.add(ing, gas, net);
                fila.add(periodo, stats);
                listaHist.add(fila);
            }
            add(tituloHist, listaHist);
        }
    }

    // ── Genera el anchor con el CSV al vuelo ──
    private Anchor crearBotonCSV(Usuario usuario) {
        StreamResource resource = new StreamResource(
            "reporte-finanzapp-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + ".csv",
            () -> {
                String csv = generarCSV(usuario);
                return new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8));
            }
        );
        resource.setContentType("text/csv");
        resource.setCacheTime(0);

        Anchor anchor = new Anchor(resource, "");
        anchor.getElement().setAttribute("download", true);

        Button btnCSV = new Button("⬇ Descargar CSV");
        btnCSV.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        btnCSV.getStyle()
            .set("background",    "#0a2622")
            .set("color",         "#34D399")
            .set("border",        "2px solid #34D399")
            .set("border-radius", "10px")
            .set("font-weight",   "700");

        anchor.add(btnCSV);
        anchor.getStyle().set("text-decoration","none");
        return anchor;
    }

    // ── Construye el contenido CSV ──
    private String generarCSV(Usuario usuario) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // BOM para que Excel abra con tildes correctas

        double ingresos     = gestorTransacciones.totalIngresos(usuario);
        double gastos       = gestorTransacciones.totalGastos(usuario);
        double saldoNeto    = ingresos - gastos;
        double saldoCuentas = gestorCuentas.calcularSaldoTotal(usuario);
        double rendimiento  = gestorInversiones.rendimientoTotalActivo(usuario);

        // ── Sección resumen ──
        sb.append("REPORTE FINANCIERO - FinanzApp\n");
        sb.append("Usuario,").append(csv(usuario.getNombre())).append("\n");
        sb.append("Fecha,").append(LocalDate.now()).append("\n\n");

        sb.append("RESUMEN FINANCIERO\n");
        sb.append("Concepto,Monto (USD)\n");
        sb.append("Total ingresos,").append(fmt(ingresos)).append("\n");
        sb.append("Total gastos,").append(fmt(gastos)).append("\n");
        sb.append("Saldo neto,").append(fmt(saldoNeto)).append("\n");
        sb.append("Saldo en cuentas,").append(fmt(saldoCuentas)).append("\n");
        sb.append("Rendimiento de inversiones,").append(fmt(rendimiento)).append("\n");
        sb.append("Patrimonio estimado,").append(fmt(saldoCuentas + rendimiento)).append("\n\n");

        // ── Sección transacciones ──
        sb.append("DETALLE DE TRANSACCIONES\n");
        sb.append("Tipo,Categoría,Descripción,Monto (USD),Fecha\n");
        List<Transaccion> transacciones = gestorTransacciones.listarPorUsuario(usuario);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        for (Transaccion t : transacciones) {
            sb.append(csv(t.getTipo())).append(",")
              .append(csv(t.getCategoria())).append(",")
              .append(csv(t.getDescripcion() != null ? t.getDescripcion() : "")).append(",")
              .append(fmt(t.getMonto())).append(",")
              .append(t.getFecha() != null ? t.getFecha().format(df) : "").append("\n");
        }

        // ── Sección gastos por categoría ──
        sb.append("\nGASTOS POR CATEGORÍA\n");
        sb.append("Categoría,Total (USD)\n");
        gestorTransacciones.clasificarGastosPorCategoria(usuario)
            .entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .forEach(e -> sb.append(csv(e.getKey())).append(",").append(fmt(e.getValue())).append("\n"));

        // ── Sección recomendaciones ──
        sb.append("\nRECOMENDACIONES\n");
        gestorReportes.generarRecomendaciones(usuario)
            .forEach(r -> sb.append(csv(r)).append("\n"));

        return sb.toString();
    }

    /** Escapa un campo CSV entre comillas si contiene coma o comillas */
    private String csv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"","\"\"") + "\"";
        }
        return s;
    }

    private Div kpiItem(String titulo, String valor, String color) {
        Div item = new Div();
        item.getStyle().set("flex","1 1 160px").set("min-width","130px");
        Span lbl = new Span(titulo);
        lbl.getStyle().set("color","#A7F3D0").set("font-size","0.75rem").set("display","block");
        Span val = new Span(valor);
        val.getStyle().set("color",color).set("font-size","1.15rem").set("font-weight","700").set("display","block");
        item.add(lbl, val);
        return item;
    }

    private String fmt(double v) { return String.format("%.2f", v); }
}
