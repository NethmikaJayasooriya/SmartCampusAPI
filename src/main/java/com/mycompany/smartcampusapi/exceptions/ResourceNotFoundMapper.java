package com.mycompany.smartcampusapi.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider // This tells Jersey to use this class for handling exceptions
public class ResourceNotFoundMapper implements ExceptionMapper<ResourceNotFoundException> {

    @Override
    public Response toResponse(ResourceNotFoundException exception) {
        // format the error as a nice JSON message
        String jsonError = "{\"error\": \"" + exception.getMessage() + "\"}";
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity(jsonError)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
