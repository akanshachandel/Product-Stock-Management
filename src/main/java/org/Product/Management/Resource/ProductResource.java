package org.Product.Management.Resource;

import java.net.URI;
import java.util.List;

import org.Product.Management.Entity.Product;
import org.Product.Management.Repository.ProductRepository;

import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {
	
	@Inject
	public ProductRepository productRepository;
  
	@GET
	@Path("/getProducts")
	public Uni<List<Product>> getAll() {
        return productRepository.findAll().list();
    }
	
	@GET
	@Path("/getSorted/{order}")
    public Uni<List<Product>> getAllSortedByPrice(@PathParam("order") String order) {
        return productRepository.find("ORDER BY price "+order).list();
    }
	
	@GET
    @Path("/getProduct/{id}")
    public Uni<Response> getById(@PathParam("id") Long id) {
        return productRepository.findById(id)
            .onItem().ifNotNull().transform(product -> Response.ok(product).build())
            .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND)::build);
    }
	
	@POST
	@Path("/addProduct")
	@WithTransaction
    public Uni<Response> create(Product product) {
        return productRepository.persist(product)
            .onItem().transform(p -> Response.created(URI.create("/products/" + p.getId())).build());
    }
	
	@PUT
    @Path("/updateProduct/{id}")
    @WithTransaction
    public Uni<Response> update(@PathParam("id") Long id, Product updated) {
        return productRepository.findById(id)
            .onItem().ifNotNull().transformToUni(existing -> {
                existing.name = updated.name;
                existing.description = updated.description;
                existing.price = updated.price;
                existing.quantity=updated.quantity;
                return productRepository.persist(existing).replaceWith(Response.ok(existing).build());
            })
             .onItem().ifNull().continueWith(Response.status(Response.Status.NOT_FOUND)::build);
    }
	
	 @DELETE
	 @Path("/deleteProduct/{id}")
	 @WithTransaction
	 public Uni<Response> delete(@PathParam("id") Long id) {
	        return productRepository.deleteById(id)
	            .onItem().transform(deleted -> deleted
	                ? Response.noContent().build()
	                : Response.status(Response.Status.NOT_FOUND).build());
	    }
	 
	 @GET
	 @Path("stockCheck/{id}")
	 public Uni<Response> checkQuantity(@PathParam("id") Long id,
	                                    @QueryParam("requestedQty") int requestedQty) {
	     return productRepository. find("id = ?1 and quantity >= ?2", id, requestedQty)
	                .firstResult()          
	                .onItem().transform(product -> product != null)
	                .onItem().transform(isAvailable -> {
	                    if (isAvailable) {
	                        return Response.ok("Quantity available").build();
	                    } else {
	                        return Response.status(Response.Status.BAD_REQUEST)
	                                       .entity("Not enough quantity").build();
	                    }
	                });
	                
	 }
	
	
}
