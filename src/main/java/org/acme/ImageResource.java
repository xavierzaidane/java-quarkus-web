package org.acme;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.File;
import java.nio.file.Files;

@Path("/uploads/products")
public class ImageResource {

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/products/";

    @GET
    @Path("/{fileName}")
    @Produces({"image/jpeg", "image/png", "image/gif", "image/webp"})
    public Response getImage(@PathParam("fileName") String fileName) {
        try {
            // Prevent directory traversal attacks
            if (fileName.contains("..") || fileName.contains("/")) {
                return Response.status(Response.Status.BAD_REQUEST).build();
            }

            File file = new File(UPLOAD_DIR + fileName);
            
            if (!file.exists()) {
                System.out.println("File not found: " + file.getAbsolutePath());
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            byte[] fileContent = Files.readAllBytes(file.toPath());
            
            // Determine media type
            String mediaType = getMediaType(fileName);
            
            return Response.ok(fileContent, mediaType)
                    .header("Content-Disposition", "inline; filename=\"" + fileName + "\"")
                    .build();
        } catch (Exception e) {
            System.err.println("Error serving image: " + e.getMessage());
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    private String getMediaType(String fileName) {
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) {
            return MediaType.APPLICATION_OCTET_STREAM;
        } else if (lowerName.endsWith(".png")) {
            return "image/png";
        } else if (lowerName.endsWith(".gif")) {
            return "image/gif";
        } else if (lowerName.endsWith(".webp")) {
            return "image/webp";
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}