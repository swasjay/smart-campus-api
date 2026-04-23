package com.smartcampus.app;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    
    public static final String BASE_URI = "http://0.0.0.0:8080/api/v1/";

    public static HttpServer startServer() {
        ResourceConfig config = new ResourceConfig();

        config.packages("com.smartcampus");

        config.register(JacksonFeature.class);

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config);
    }

    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();

        LOG.info("=======================================================");
        LOG.info("  Smart Campus API - Server Started");
        LOG.info("=======================================================");
        LOG.info("  Discovery : http://localhost:8080/api/v1/");
        LOG.info("  Rooms     : http://localhost:8080/api/v1/rooms");
        LOG.info("  Sensors   : http://localhost:8080/api/v1/sensors");
        LOG.info("  Test 500  : http://localhost:8080/api/v1/trigger500");
        LOG.info("=======================================================");
        LOG.info("  Press ENTER to stop the server.");

        System.in.read();
        server.shutdown();
        LOG.info("Server stopped.");
    }
}