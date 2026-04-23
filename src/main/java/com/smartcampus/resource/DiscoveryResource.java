package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Response discover() {
        return buildResponse();
    }

    @GET
    @Path("discovery")
    public Response discoverNamed() {
        return buildResponse();
    }

    private Response buildResponse() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("apiName", "Smart Campus API");
        info.put("version", "1.0.0");
        info.put("status",  "running");

        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("team",  "Campus Facilities Engineering");
        contact.put("email", "api@university.edu");
        info.put("contact", contact);

        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("rooms",   "http://localhost:8080/api/v1/rooms");
        resources.put("sensors", "http://localhost:8080/api/v1/sensors");
        info.put("resources", resources);

        Map<String, String> endpoints = new LinkedHashMap<>();
        endpoints.put("GET    all rooms",       "/api/v1/rooms");
        endpoints.put("POST   create room",     "/api/v1/rooms");
        endpoints.put("GET    room by id",      "/api/v1/rooms/{id}");
        endpoints.put("DELETE room",            "/api/v1/rooms/{id}");
        endpoints.put("GET    all sensors",     "/api/v1/sensors");
        endpoints.put("GET    filter sensors",  "/api/v1/sensors?type={type}");
        endpoints.put("POST   create sensor",   "/api/v1/sensors");
        endpoints.put("GET    sensor by id",    "/api/v1/sensors/{id}");
        endpoints.put("GET    readings",        "/api/v1/sensors/{id}/readings");
        endpoints.put("POST   reading",         "/api/v1/sensors/{id}/readings");
        endpoints.put("GET    trigger 500",     "/api/v1/trigger500");
        info.put("endpoints", endpoints);

        return Response.ok(info).build();
    }

    @GET
    @Path("trigger500")
    public Response trigger500() {
        String s = null;
        s.length(); 
        return Response.ok().build(); 
    }
}