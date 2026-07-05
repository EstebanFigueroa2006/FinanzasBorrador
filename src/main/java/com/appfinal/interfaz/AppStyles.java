package com.appfinal.interfaz;

import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.PageTitle;

/**
 * Clase auxiliar que inyecta el CSS global en toda la app via @CssImport.
 * No necesita ser navegable; se carga porque está en el mismo paquete escaneado.
 */
@CssImport("./styles/shared-styles.css")
public class AppStyles {
    // Solo sirve como portador de la anotación @CssImport
}
