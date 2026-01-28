package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;

@Path("/register")
public class RegisterResource {

    @Inject
    Template register;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getRegisterPage(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        return register.data("title", "Register", "user", user, "error", null);
    }

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response register(@FormParam("username") String username,
                             @FormParam("password") String password,
                             @FormParam("email") String email) {
        // Check if username already exists
        User existingUser = User.findByUsername(username);
        if (existingUser != null) {
            return Response.ok(register.data("error", "Username already exists", "user", null)).status(Response.Status.BAD_REQUEST).build();
        }

        User user = new User();
        user.username = username;
        user.password = password;
        user.email = email;
        user.persist();

        return Response.status(Response.Status.FOUND)
                .location(URI.create("/login"))
                .build();
    }
}