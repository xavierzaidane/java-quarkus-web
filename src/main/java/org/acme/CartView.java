package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.net.URI;

@Path("/view-cart")
public class CartView {

    @Inject
    Template cart;

    @CookieParam("CART_ID")
    Long cartId;

    private Cart resolveCart(NewCookie[] newCookieHolder) {
        Cart c = null;
        if (cartId != null) {
            c = Cart.findById(cartId);
        }
        if (c == null) {
            c = new Cart();
            c.persist();
            newCookieHolder[0] = new NewCookie.Builder("CART_ID")
                .value(c.id.toString())
                .path("/")
                .build();
        }
        return c;
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    @Transactional
    public Response get(@CookieParam("username") String username) {
        User user = null;
        if (username != null && !username.isEmpty()) {
            user = User.findByUsername(username);
        }
        NewCookie[] cookieHolder = new NewCookie[1];
        Cart c = resolveCart(cookieHolder);
        TemplateInstance ti = cart
                .data("title", "Cart")
                .data("navActive", "cart")
                .data("cart", c)
                .data("items", c.items)
                .data("total", c.total())
                .data("user", user);
        Response.ResponseBuilder rb = Response.ok(ti);
        if (cookieHolder[0] != null) {
            rb.cookie(cookieHolder[0]);
        }
        return rb.build();
    }

    @POST
    @Path("/checkout")
    @Transactional
    public Response checkout(@CookieParam("username") String username) {
        NewCookie[] cookieHolder = new NewCookie[1];
        Cart c = resolveCart(cookieHolder);

        if (c.items.isEmpty()) {
            return Response.seeOther(URI.create("/view-cart")).build();
        }

        // Create and persist order FIRST
        Order order = new Order();
        order.totalAmount = c.total();
        if (username != null && !username.isEmpty()) {
            User user = User.findByUsername(username);
            order.user = user;
        }
        
        // Persist order before adding items
        order.persist();

        // Now add order items
        for (CartItem cartItem : c.items) {
            OrderItem orderItem = new OrderItem();
            orderItem.order = order;  // Reference persisted order
            orderItem.product = cartItem.product;
            orderItem.quantity = cartItem.quantity;
            orderItem.price = cartItem.unitPrice;
            orderItem.persist();  // Now this will work
            order.items.add(orderItem);
        }

        // Clear cart
        for (CartItem item : c.items) {
            item.product.stock -= (item.quantity - item.quantity); // Restore original
            item.delete();
        }
        c.items.clear();
        c.delete();

        NewCookie expiredCookie = new NewCookie.Builder("CART_ID")
            .value("")
            .path("/")
            .maxAge(0)
            .build();

        return Response.seeOther(URI.create("/view-products"))
                .cookie(expiredCookie)
                .build();
    }

    @POST
    @Path("/add")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response add(@FormParam("productId") Long productId,
                        @FormParam("quantity") @DefaultValue("1") int quantity) {
        NewCookie[] cookieHolder = new NewCookie[1];
        Cart c = resolveCart(cookieHolder);
        Product p = Product.findById(productId);
        if (p != null && quantity > 0 && p.stock >= quantity) {
            CartItem existing = c.findItemByProductId(productId);
            if (existing == null) {
                CartItem item = new CartItem();
                item.cart = c;
                item.product = p;
                item.quantity = quantity;
                item.unitPrice = p.price;
                item.persist();
                c.items.add(item);
            } else {
                existing.quantity += quantity;
            }
            p.stock -= quantity;
        }
        Response.ResponseBuilder rb = Response.seeOther(URI.create("/view-cart"));
        if (cookieHolder[0] != null) rb.cookie(cookieHolder[0]);
        return rb.build();
    }

    @POST
    @Path("/update")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response update(@FormParam("itemId") Long itemId,
                           @FormParam("quantity") int quantity) {
        CartItem item = CartItem.findById(itemId);
        if (item != null) {
            int oldQuantity = item.quantity;
            Product product = item.product;
            
            if (quantity <= 0) {
                // Restore stock when removing item
                product.stock += oldQuantity;
                item.delete();
            } else if (quantity != oldQuantity) {
                // Update stock based on quantity change
                int difference = oldQuantity - quantity;
                product.stock += difference;
                item.quantity = quantity;
            }
        }
        return Response.seeOther(URI.create("/view-cart")).build();
    }

    @POST
    @Path("/remove")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response remove(@FormParam("itemId") Long itemId) {
        CartItem item = CartItem.findById(itemId);
        if (item != null) {
            // Restore product stock before deleting
            Product product = item.product;
            product.stock += item.quantity;
            
            // Delete the cart item
            item.delete();
        }
        return Response.seeOther(URI.create("/view-cart")).build();
    }

    @POST
    @Path("/clear")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Transactional
    public Response clear() {
        NewCookie[] cookieHolder = new NewCookie[1];
        Cart c = resolveCart(cookieHolder);
        
        // Restore stock for all items before clearing
        for (CartItem item : c.items) {
            item.product.stock += item.quantity;
        }
        
        c.items.forEach(CartItem::delete);
        c.items.clear();
        return Response.seeOther(URI.create("/view-cart")).build();
    }
}