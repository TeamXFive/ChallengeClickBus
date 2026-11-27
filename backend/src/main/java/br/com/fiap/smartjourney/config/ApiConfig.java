package br.com.fiap.smartjourney.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature;

public class ApiConfig extends ResourceConfig {

    public ApiConfig() {
        // Registra controllers, filtros e tratadores de erro desses pacotes
        packages("br.com.fiap.smartjourney.controller",
                "br.com.fiap.smartjourney.security",
                "br.com.fiap.smartjourney.exception",
                "br.com.fiap.smartjourney.config");
        // Faz o @RolesAllowed("OPERATOR") funcionar nos controllers
        register(RolesAllowedDynamicFeature.class);
    }
}
