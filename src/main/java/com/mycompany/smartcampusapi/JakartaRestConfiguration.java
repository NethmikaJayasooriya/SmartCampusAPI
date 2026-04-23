package com.mycompany.smartcampusapi;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

@ApplicationPath("/api/v1")
public class JakartaRestConfiguration extends ResourceConfig {

    public JakartaRestConfiguration() {
        packages("com.mycompany.smartcampusapi");
        property(ServerProperties.WADL_FEATURE_DISABLE, true);
    }
}