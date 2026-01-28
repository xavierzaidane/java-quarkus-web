package org.acme;

import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

@Path("/logout")
public class LogoutResource {

    @POST
    public Response logout() {
        return Response.status(Response.Status.FOUND)
                .location(java.net.URI.create("/"))
                .cookie(new NewCookie.Builder("username")
                    .value("")
                    .path("/")
                    .maxAge(0)
                    .httpOnly(true)
                    .build())
                .build();
    }
}