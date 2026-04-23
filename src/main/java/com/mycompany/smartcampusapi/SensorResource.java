package com.mycompany.smartcampusapi;

import com.mycompany.smartcampusapi.database.DataStore;
import com.mycompany.smartcampusapi.models.Room;
import com.mycompany.smartcampusapi.models.Sensor;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import com.mycompany.smartcampusapi.exceptions.LinkedResourceNotFoundException;
import com.mycompany.smartcampusapi.exceptions.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Path("/sensors") // base path for sensors
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorResource {

    // GET /api/v1/sensors - fetch all sensors, with optional filtering by type
    // Example: /sensors?type=Temperature
    @GET
    public Response getAllSensors(@QueryParam("type") String type) {
        Collection<Sensor> allSensors = DataStore.getSensors().values();
        
        // if user wants to filter by sensor type
        if (type != null && !type.trim().isEmpty()) {
            List<Sensor> filteredSensors = new ArrayList<>();
            for (Sensor sensor : allSensors) {
                if (sensor.getType().equalsIgnoreCase(type)) {
                    filteredSensors.add(sensor);
                }
            }
            return Response.ok(filteredSensors).build();
        }
        
        // if no filter, return all
        return Response.ok(allSensors).build();
    }

    // GET /api/v1/sensors/{sensorId} - fetch a specific sensor
    @GET
    @Path("/{sensorId}")
    public Response getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = DataStore.getSensors().get(sensorId);
        
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " not found");
        }
        
        return Response.ok(sensor).build();
    }

    // POST /api/v1/sensors - create a new sensor and link to a room
    @POST
    public Response createSensor(Sensor sensor) {
        
        // check for missing fields
        if (sensor.getId() == null || sensor.getRoomId() == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Sensor ID and Room ID are required\"}").build();
        }

        // check if the room actually exists before assigning the sensor
        Room room = DataStore.getRooms().get(sensor.getRoomId());
        if (room == null) {
            throw new LinkedResourceNotFoundException("Cannot assign sensor to a non-existent room");
        }

        // save the sensor
        DataStore.getSensors().put(sensor.getId(), sensor);
        
        // add this sensor's ID to the room's sensor list (linking)
        room.getSensorIds().add(sensor.getId());
        
        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    // Sub-resource locator for Sensor Readings
    @Path("/{sensorId}/readings")
    public SensorReadingResource getSensorReadingResource() {
        return new SensorReadingResource();
    }
}