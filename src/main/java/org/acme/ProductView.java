package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.CookieParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.transaction.Transactional;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import org.jboss.resteasy.reactive.RestForm;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.net.URI;
import java.io.File;

@Path("/view-products")
public class ProductView {

    @Inject
    Template product;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/products/";
    private static final String CURRENCY = "¥"; // Changed to Yuan

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        List<Product> productList = Product.listAll();
        // provide title/nav data for header include and the products list for the template
        return product
                .data("products", productList)
                .data("title", "Products")
                .data("navActive", "products")
                .data("user", user)
                .data("currency", CURRENCY);
    }

    // Create
    @POST
    @Path("/create")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Transactional
    public Response create(@RestForm String name,
                           @RestForm String description,
                           @RestForm Double price,
                           @RestForm int stock,
                           @RestForm FileUpload imagePath) {
        try {
            Product p = new Product();
            p.name = name;
            p.description = description;
            p.price = price;
            p.stock = stock;

            // Handle image upload
            if (imagePath != null && imagePath.size() > 0) {
                try {
                    String imageFileName = saveUploadedFile(imagePath);
                    p.imagePath = "/uploads/products/" + imageFileName;
                } catch (Exception e) {
                    System.err.println("Image upload failed: " + e.getMessage());
                    e.printStackTrace();
                    p.imagePath = "/images/placeholder.png";
                }
            } else {
                p.imagePath = "/images/placeholder.png";
            }

            p.persist();
            return Response.seeOther(URI.create("/view-products")).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    // Update
    @POST
    @Path("/update")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Transactional
    public Response update(@RestForm Long id,
                           @RestForm String name,
                           @RestForm String description,
                           @RestForm Double price,
                           @RestForm int stock,
                           @RestForm FileUpload imagePath) {
        try {
            Product p = Product.findById(id);
            if (p != null) {
                p.name = name;
                p.description = description;
                p.price = price;
                p.stock = stock;

                // Handle image upload if new image provided
                if (imagePath != null && imagePath.size() > 0) {
                    try {
                        String imageFileName = saveUploadedFile(imagePath);
                        p.imagePath = "/uploads/products/" + imageFileName;
                    } catch (Exception e) {
                        System.err.println("Image upload failed: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
            return Response.seeOther(URI.create("/view-products")).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    // Delete
    @POST
    @Path("/delete")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response delete(@RestForm Long id) {
        try {
            Product p = Product.findById(id);
            if (p != null) {
                // Delete all cart items that reference this product
                List<CartItem> cartItems = CartItem.find("product.id", id).list();
                for (CartItem item : cartItems) {
                    item.delete();
                }

                // Delete all order items that reference this product
                List<OrderItem> orderItems = OrderItem.find("product.id", id).list();
                for (OrderItem item : orderItems) {
                    item.delete();
                }

                // Now delete the product
                p.delete();
            }
            return Response.seeOther(URI.create("/view-products")).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    // Helper method to save uploaded file
    private String saveUploadedFile(FileUpload fileUpload) throws Exception {
        // Create uploads directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Generate unique filename
        String timestamp = String.valueOf(System.currentTimeMillis());
        String originalFileName = fileUpload.fileName();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = "product_" + timestamp + fileExtension;

        // Full path where file will be saved
        String fullPath = UPLOAD_DIR + newFileName;
        
        System.out.println("Saving file to: " + fullPath);
        System.out.println("Original filename: " + originalFileName);
        System.out.println("File size: " + fileUpload.size());

        // Save file
        Files.copy(
            fileUpload.filePath(),
            Paths.get(fullPath)
        );

        System.out.println("File saved successfully: " + newFileName);
        return newFileName;
    }
}

// Shop Page Controller
@Path("/shop")
class ShopView {
    @Inject
    Template shop;

    private static final String CURRENCY = "¥"; // Yuan

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance shop(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        List<Product> productList = Product.listAll();
        return shop
                .data("products", productList)
                .data("title", "Shop")
                .data("navActive", "shop")
                .data("user", user)
                .data("currency", CURRENCY);
    }
}

// Home Page Controller
@Path("/")
class HomeView {
    @Inject
    Template home;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance homeView(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        return home
                .data("navActive", "home")
                .data("title", "Home")
                .data("user", user);
    }
}
