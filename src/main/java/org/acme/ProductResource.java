package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {
    
    @Inject
    Template product;

    

    @GET
    public List<Product> getAll() {
        return Product.listAll();
    }

    @GET
    @Path("{id}")
    public Product getById(@PathParam("id") Long id) {
        return Product.findById(id);
    }

    @POST
    public Product create(Product product) {
        if (product.imagePath == null || product.imagePath.isEmpty()) {
            product.imagePath = "/images/placeholder.png";
        }
        product.persist();
        return product;
    }

    @PUT
    @Path("{id}")
    public Product update(@PathParam("id") Long id, Product updated) {
        Product product = Product.findById(id);
        if (product == null) {
            throw new NotFoundException();
        }
        product.name = updated.name;
        product.description = updated.description;
        product.price = updated.price;
        if (updated.imagePath != null && !updated.imagePath.isEmpty()) {
            product.imagePath = updated.imagePath;
        }
        return product;
    }

    @DELETE
    @Path("{id}")
    public void delete(@PathParam("id") Long id) {
        Product product = Product.findById(id);
        if (product != null) {
            product.delete();
        }
    }

    @GET
    @Path("/view")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance viewProducts() {
        return product.data("products", Product.listAll());
    }
}
