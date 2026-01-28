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
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Path("/login")
public class LoginResource {

    @Inject
    Template login;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getLoginPage(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        return login.data("title", "Login", "user", user, "error", null);
    }

    @POST
    @Produces(MediaType.TEXT_HTML)
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response login(@FormParam("username") String username,
                          @FormParam("password") String password,
                          @FormParam("remember") String remember) {
        User user = User.find("username", username).firstResult();
        if (user != null && user.password.equals(password)) {
            String redirectPath = "/";
            boolean rememberMe = remember != null && (remember.equalsIgnoreCase("on") || remember.equalsIgnoreCase("true"));
            int maxAgeSeconds = rememberMe ? 30 * 24 * 60 * 60 : 60 * 60;

            return Response.status(Response.Status.FOUND)
                    .location(URI.create(redirectPath))
                    .cookie(new NewCookie.Builder("username")
                        .value(URLEncoder.encode(username, StandardCharsets.UTF_8))
                        .path("/")
                        .maxAge(maxAgeSeconds)
                        .httpOnly(true)
                        .build())
                    .build();
        } else {
            return Response.ok(login.data("error", "Invalid credentials", "user", null)).status(Response.Status.UNAUTHORIZED).build();
        }
    }
}