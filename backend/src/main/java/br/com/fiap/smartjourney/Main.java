package br.com.fiap.smartjourney;

import br.com.fiap.smartjourney.config.ApiConfig;
import br.com.fiap.smartjourney.config.Database;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.net.URI;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        String port = System.getenv().getOrDefault("PORT", "8080");
        Database.init("smartjourney");

        // 0.0.0.0 deixa o emulador Android e os equipamentos do terminal acessarem a API
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create("http://0.0.0.0:" + port + "/"), new ApiConfig());
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));

        System.out.println("Smart Journey API rodando em http://localhost:" + port);
        Thread.currentThread().join();
    }
}
