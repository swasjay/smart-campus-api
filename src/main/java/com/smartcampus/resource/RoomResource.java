package com.smartcampus.resource;

import com.smartcampus.exception.ExceptionFactory;
import com.smartcampus.model.Room;
import com.smartcampus.store.DataStore;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    private final DataStore store = DataStore.getInstance();

    @GET
    public Response getAllRooms() {
        Collection<Room> allRooms = store.getRooms().values();
        return Response.ok(allRooms).build();
    }

    @POST
    public Response createRoom(Room room) {

        if (room == null || room.getId() == null || room.getId().isBlank()) {
            return error(400, "Bad Request",
                    "Request body must include a non-empty 'id' field.");
        }

        if (store.getRoom(room.getId()) != null) {
            return error(409, "Conflict",
                    "A room with id " + room.getId() + " already exists.");
        }

        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }

        store.putRoom(room.getId(), room);

        URI location = URI.create("/api/v1/rooms/" + room.getId());
        return Response.created(location).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRoom(roomId);
        if (room == null) {
            return error(404, "Not Found",
                    "No room found with id " + roomId + ".");
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {

        Room room = store.getRoom(roomId);
        if (room == null) {
            return error(404, "Not Found",
                    "No room found with id " + roomId + ".");
        }

        int count = room.getSensorIds().size();
        if (count > 0) {
            throw ExceptionFactory.roomNotEmpty(roomId, count);
        }

        store.deleteRoom(roomId);
        return Response.noContent().build();
    }

    private Response error(int status, String error, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",  status);
        body.put("error",   error);
        body.put("message", message);
        return Response.status(status).entity(body).build();
    }
}