package org.Product.Management;

import io.quarkus.hibernate.reactive.panache.PanacheQuery;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.Product.Management.Entity.Product;
import org.Product.Management.Repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.util.List;

@QuarkusTest
class ProductResourceTest {

    @InjectMock  // ✅ Quarkus will inject a Mockito mock
    ProductRepository productRepository;

    @Test
    void testPostProduct() {
        // build request JSON
        JsonObject jsonObject = Json.createObjectBuilder()
                .add("id", 10L)
                .add("name", "Laptop")
                .add("description", "Electronics")
                .add("price", 60000)
                .add("quantity", 10)
                .build();

        // mock repository behavior
        Product mockProduct = new Product();
        mockProduct.id = 10L;
        mockProduct.name = "Laptop";
        mockProduct.description = "Electronics";
        mockProduct.price = 60000;
        mockProduct.quantity = 10;

        Mockito.when(productRepository.persist(Mockito.any(Product.class)))
               .thenReturn(Uni.createFrom().item(mockProduct));

        // call endpoint
        RestAssured.given()
                .contentType(MediaType.APPLICATION_JSON)
                .body(jsonObject.toString())
                .when()
                .post("/products/addProduct")   // ✅ leading slash
                .then()
                .statusCode(Response.Status.CREATED.getStatusCode());
    }

    private Product buildProduct(Long id, String name, int qty, double price) {
        Product p = new Product();
        p.id = id;
        p.name = name;
        p.description = "desc-" + name;
        p.quantity = qty;
        p.price = price;
        return p;
    }
    
    @Test
    void testGetAllProducts() {
    	Product p = buildProduct(1L, "Laptop", 10, 60000);
    	PanacheQuery<Product> query=Mockito.mock(PanacheQuery.class);

    	Mockito.when(productRepository.findAll())
        .thenReturn(query);
        Mockito.when(query.list())
               .thenReturn(Uni.createFrom().item(List.of(p)));

        RestAssured.given()
                .when().get("/products/getProducts")
                .then()
                .statusCode(200);
    }
    
    @Test
    void testGetProduct() {
    	Product p = buildProduct(2L, "Phone", 5, 20000);

        Mockito.when(productRepository.findById(2L))
               .thenReturn(Uni.createFrom().item(p));

        RestAssured.given()
                .when().get("/products/getProduct/2")
                .then()
                .statusCode(200);
    }
    
    @Test
    void testGetById_notFound() {
        Mockito.when(productRepository.findById(99L))
               .thenReturn(Uni.createFrom().nullItem());

        RestAssured.given()
                .when().get("/products/getProduct/99")
                .then()
                .statusCode(404);
    }
    @Test
    void testUpdateProduct_found() {
        Product existing = buildProduct(4L, "TV", 2, 50000);
        Product updated = buildProduct(4L, "SmartTV", 3, 55000);

        Mockito.when(productRepository.findById(4L))
               .thenReturn(Uni.createFrom().item(existing));
        Mockito.when(productRepository.persist(Mockito.any(Product.class)))
               .thenReturn(Uni.createFrom().item(updated));

        RestAssured.given()
                .contentType("application/json")
                .body("{\"name\":\"SmartTV\",\"description\":\"desc-SmartTV\",\"price\":55000,\"quantity\":3}")
                .when().put("/products/updateProduct/4")
                .then()
                .statusCode(200);
    }

    @Test
    void testUpdateProduct_notFound() {
        Mockito.when(productRepository.findById(100L))
               .thenReturn(Uni.createFrom().nullItem());

        RestAssured.given()
                .contentType("application/json")
                .body("{\"name\":\"NonExistent\",\"description\":\"none\",\"price\":1000,\"quantity\":1}")
                .when().put("/products/updateProduct/100")
                .then()
                .statusCode(404);
    }

    @Test
    void testDeleteProduct_success() {
        Mockito.when(productRepository.deleteById(5L))
               .thenReturn(Uni.createFrom().item(true));

        RestAssured.given()
                .when().delete("/products/deleteProduct/5")
                .then()
                .statusCode(204);
    }

    @Test
    void testDeleteProduct_notFound() {
        Mockito.when(productRepository.deleteById(200L))
               .thenReturn(Uni.createFrom().item(false));

        RestAssured.given()
                .when().delete("/products/deleteProduct/200")
                .then()
                .statusCode(404);
    }

    @Test
    void testStockCheck_available() {
        Product p = buildProduct(6L, "Camera", 15, 25000);
    	PanacheQuery<Product> query=Mockito.mock(PanacheQuery.class);

        Mockito.when(productRepository.find("id = ?1 and quantity >= ?2", 6L, 10))
               .thenReturn(query);
        Mockito.when(query.firstResult())
        .thenReturn(Uni.createFrom().item(p));

        RestAssured.given()
                .when().get("/products/stockCheck/6?requestedQty=10")
                .then()
                .statusCode(200);
    }

   
   }