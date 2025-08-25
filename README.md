# **Product Microservice (Product MS)**

## **Project / Thesis Topic**
**Development of an e-commerce application based on microservices architecture**

## **Description**
This microservice is part of a **master's thesis project**. It manages all product-related operations for the web shop application, including creation, updates, retrieval, and deletion of products. It uses **Hibernate** for database interactions and is secured with **Keycloak** using **JWT-based authentication** and role-based access control.  
Product MS also communicates asynchronously with other services via **Apache Kafka** and uses scheduled **DB-triggered jobs** to propagate changes.

---

## **Technologies**
- **Java 17+**  
- **Spring Boot**  
- **Hibernate / JPA**  
- **Keycloak** (JWT authentication & authorization)  
- **Apache Kafka**  
- **MySQL**  
- **Maven**

---

## **Prerequisites**
- Java 17+ installed  
- Maven installed  
- Docker & Docker Compose (for Keycloak, Kafka, Zookeeper, and MySQL)

---

## **Ports**
- **Product MS:** 8081  
- **Keycloak:** 8084  
- **Kafka:** 9092  
- **Zookeeper:** 2181  
- **MySQL:** 3307 (or configured in `application.properties`)

---

## **Installation & Running**
1. **Clone the repository:**  
```bash
git clone <repository-url>
cd product-ms
```
2. **Run with Maven:**
```bash
mvn spring-boot:run
```

# **Product Microservice (Product MS) - API Endpoints**

## **Products**
- `GET /products` – List all products  (**JWT, USER or ADMIN role required**)
- `GET /products/{id}` – Get product by ID (**JWT, USER or ADMIN role required**) 
- `POST /products` – Create new product (**JWT, ADMIN role required**)  
- `PUT /products/{id}` – Update product (**JWT, ADMIN role required**)  
- `DELETE /products/{id}` – Delete product (**JWT, ADMIN role required**)  

## **Categories**
- `GET /category` – List all categories (**JWT, USER or ADMIN role required**)  
- `GET /category/{id}` – Get category by ID (**JWT, USER or ADMIN role required**)  
- `POST /category` – Create new category (**JWT, ADMIN role required**)  
- `PUT /category` – Update category (**JWT, ADMIN role required**)  
- `DELETE /category/{id}` – Delete category (**JWT, ADMIN role required**)  

## **Authentication**
- Secured via **Keycloak**  
- **JWT token** required for creating, updating, and deleting products and categories  

## **Kafka & DB Jobs**
- Product MS sends **events to Kafka** when products or categories are created/updated/deleted  
- **DB-triggered jobs** detect changes and propagate events for asynchronous communication with **Order MS**

