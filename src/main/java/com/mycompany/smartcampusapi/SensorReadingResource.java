package com.mycompany.smartcampusapi;

import com.mycompany.smartcampusapi.database.DataStore;
import com.mycompany.smartcampusapi.models.Sensor;
import com.mycompany.smartcampusapi.models.SensorReading;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import com.mycompany.smartcampusapi.exceptions.SensorUnavailableException;
import com.mycompany.smartcampusapi.exceptions.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    // GET /api/v1/sensors/{sensorId}/readings - get all readings for a specific sensor
    @GET
    public Response getSensorReadings(@PathParam("sensorId") String sensorId) {
        
        // check if the sensor exists first
        if (!DataStore.getSensors().containsKey(sensorId)) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " not found");
        }

        // get readings or return empty list if there are none
        List<SensorReading> readings = DataStore.getSensorReadings().getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }

    // POST /api/v1/sensors/{sensorId}/readings - add a new reading
    @POST
    public Response addSensorReading(@PathParam("sensorId") String sensorId, SensorReading reading) {
        
        // check if sensor exists before adding a reading
        Sensor sensor = DataStore.getSensors().get(sensorId);
        if (sensor == null) {
            throw new ResourceNotFoundException("Sensor with ID " + sensorId + " not found");
        }
        
        // cannot add reading to a sensor in MAINTENANCE
        if (sensor.getStatus() != null && sensor.getStatus().equalsIgnoreCase("MAINTENANCE")) {
            throw new SensorUnavailableException("Sensor is currently in MAINTENANCE mode and cannot accept new readings");
        }

        // generate a random ID for the reading if not provided
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }
        
        // set current time if timestamp is not provided
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // get existing readings list for this sensor, or create a new list
        List<SensorReading> readings = DataStore.getSensorReadings().getOrDefault(sensorId, new ArrayList<>());
        readings.add(reading);
        
        // save back to our datastore
        DataStore.getSensorReadings().put(sensorId, readings);

        // automatically update the sensor's current value
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}