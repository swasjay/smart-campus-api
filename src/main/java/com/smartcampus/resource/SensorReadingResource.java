package com.smartcampus.resource;

import com.smartcampus.exception.ExceptionFactory;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {
    private final String    sensorId;
    private final DataStore store = DataStore.getInstance();

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }
    @GET
    public Response getReadings() {
        Sensor sensor = store.getSensor(sensorId);
        if (sensor == null) {
            return error(404, "Not Found",
                    "No sensor found with id " + sensorId + ".");
        }
        List<SensorReading> history = store.getReadings(sensorId);
        return Response.ok(history).build();
    }

    @POST
    public Response addReading(SensorReading incoming) {
        Sensor sensor = store.getSensor(sensorId);
        if (sensor == null) {
            return error(404, "Not Found",
                    "No sensor found with id " + sensorId + ".");
        }

        if (!"ACTIVE".equalsIgnoreCase(sensor.getStatus())) {
            throw ExceptionFactory.sensorUnavailable(sensorId, sensor.getStatus());
        }
        
        if (incoming == null) {
            return error(400, "Bad Request",
                    "Request body with a 'value' field is required.");
        }

        String id = (incoming.getId() != null && !incoming.getId().isBlank())
                    ? incoming.getId()
                    : UUID.randomUUID().toString();

        long ts = incoming.getTimestamp() > 0
                  ? incoming.getTimestamp()
                  : System.currentTimeMillis();

        SensorReading reading = new SensorReading(id, ts, incoming.getValue());
        
        store.addReading(sensorId, reading);

        sensor.setCurrentValue(reading.getValue());
        
        URI location = URI.create(
                "/api/v1/sensors/" + sensorId + "/readings/" + id);
        return Response.created(location).entity(reading).build();
    }

    private Response error(int status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",  status);
        body.put("error",   error);
        body.put("message", message);
        return Response.status(status).entity(body).build();
    }
}