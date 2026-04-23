package com.mycompany.smartcampusapi;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDiscoveryInfo() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("version", "v1.0");
        metadata.put("admin_contact", "admin@smartcampus.ac.uk");
        metadata.put("description", "Smart Campus Sensor & Room Management API");
        Map<String, String> resources = new HashMap<>();
        resources.put("rooms", "/api/v1/rooms");
        resources.put("sensors", "/api/v1/sensors");
        metadata.put("resources", resources);
        return Response.ok(metadata).build();
    }

    // add— 500 demo
    @GET
    @Path("/break")
    @Produces(MediaType.APPLICATION_JSON)
    public Response triggerError() {
        String s = null;
        s.length();
        return Response.ok().build();
    }

}