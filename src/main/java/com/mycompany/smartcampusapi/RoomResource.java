package com.mycompany.smartcampusapi;

import com.mycompany.smartcampusapi.database.DataStore;
import com.mycompany.smartcampusapi.models.Room;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import com.mycompany.smartcampusapi.exceptions.RoomNotEmptyException;
import com.mycompany.smartcampusapi.exceptions.ResourceNotFoundException;
import java.util.Collection;

@Path("/rooms") // base path for this class
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource {

    // GET /api/v1/rooms - fetch all rooms
    @GET
    public Response getAllRooms() {
        // get all rooms from our hashmap
        Collection<Room> rooms = DataStore.getRooms().values();
        return Response.ok(rooms).build();
    }

   // GET /api/v1/rooms/{roomId}
    @GET
    @Path("/{roomId}")
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);
        
        if (room == null) {
            // throw our custom exception instead of manual Response building
            throw new ResourceNotFoundException("Room with ID " + roomId + " was not found");
        }
        
        return Response.ok(room).build();
    }

    // POST /api/v1/rooms - create a new room
    @POST
    public Response createRoom(Room room) {
        // check if ID is missing
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Room ID is required\"}").build();
        }

        // save to our static map
        DataStore.getRooms().put(room.getId(), room);
        
        // return 201 created status
        return Response.status(Response.Status.CREATED)
                .entity(room)
                .header("Location", "/api/v1/rooms/" + room.getId())
                .build();
    }

    // DELETE /api/v1/rooms/{roomId} - delete a room
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.getRooms().get(roomId);
        
        if (room == null) {
            throw new ResourceNotFoundException("Room with ID " + roomId + " not found");
        }

        // business logic: cannot delete if sensors are attached
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Cannot delete room with active sensors");
        }

        DataStore.getRooms().remove(roomId);
        return Response.noContent().build(); // 204 no content for successful deletion
    }
}