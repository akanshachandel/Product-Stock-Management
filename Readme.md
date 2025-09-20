Overview

Product Stock Management is a RESTful API built using Quarkus and Hibernate Reactive Panache for managing products and their stock in a reactive and scalable way.
The application allows clients to perform CRUD operations on products, check stock availability, and sort products by price.# product-stock-management

Features
->Create new products with attributes like name, description, price, and quantity.
->Read all products or individual products by ID.
->Update product details.
->Delete products.
->Stock Check: verify if the requested quantity is available.
->Sort Products by price (ascending/descending).

Technologies Used
->Java 17
->Quarkus (Reactive REST API)
->Hibernate Reactive Panache (Reactive ORM)
->SmallRye Mutiny (Reactive programming)
->Jakarta EE (JAX-RS, CDI)
->JUnit 5 & Mockito (Unit testing)
->RestAssured (Integration testing)
->PostgreSQL (optional for persistence)


Endpoints
Method	URL	Description
GET	    /products/getProducts	        Retrieve all products
GET	    /products/getSorted/{order}	    Retrieve products sorted by price (asc or desc)
GET	    /products/getProduct/{id}	    Retrieve a product by ID
POST    /products/addProduct	        Add a new product
PUT	    /products/updateProduct/{id}	Update an existing product
DELETE	/products/deleteProduct/{id}	Delete a product


How to Run:
You can run this application using command mvn quarkus:run
It can be tested on swagger ui using ui http://localhost:9090/q/swagger-ui/
