package com.smartcampus.resource;

import com.smartcampus.exception.ExceptionFactory;
import com.smartcampus.model.Sensor;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    private final DataStore store = DataStore.getInstance();
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        Collection<Sensor> all = store.getSensors().values();

        if (type == null || type.isBlank()) {
            return Response.ok(all).build();
        }

        List<Sensor> filtered = all.stream()
                .filter(s -> type.equalsIgnoreCase(s.getType()))
                .collect(Collectors.toList());

        return Response.ok(filtered).build();
    }
    
    @POST
    public Response createSensor(Sensor sensor) {

        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            return error(400, "Bad Request",
                    "Request body must include a non-empty 'id' field.");
        }
        
        if (sensor.getRoomId() == null || store.getRoom(sensor.getRoomId()) == null) {
            throw ExceptionFactory.linkedNotFound(sensor.getRoomId(), "Room");
        }

        if (store.getSensor(sensor.getId()) != null) {
            return error(409, "Conflict",
                    "A sensor with id " + sensor.getId() + " already exists.");
        }

        if (sensor.getStatus() == null || sensor.getStatus().isBlank()) {
            sensor.setStatus("ACTIVE");
        }

        store.putSensor(sensor);

        URI location = URI.create("/api/v1/sensors/" + sensor.getId());
        return Response.created(location).entity(sensor).build();
    }
    
    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = store.getSensor(sensorId);
        if (sensor == null) {
            return error(404, "Not Found",
                    "No sensor found with id " + sensorId + ".");
        }
        return Response.ok(sensor).build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(
            @PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }

    private Response error(int status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",  status);
        body.put("error",   error);
        body.put("message", message);
        return Response.status(status).entity(body).build();
    }
}