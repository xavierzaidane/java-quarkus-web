# quarkus-ecommerce

This is an eCommerce platform built using Quarkus and Qute, featuring complete CRUD functionality for managing products.

## Project Structure

```
quarkus-ecommerce
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── ecommerce
│   │   │           ├── controller
│   │   │           │   └── ProductController.java
│   │   │           ├── model
│   │   │           │   └── Product.java
│   │   │           ├── repository
│   │   │           │   └── ProductRepository.java
│   │   │           └── service
│   │   │               └── ProductService.java
│   │   └── resources
│   │       ├── META-INF
│   │       │   └── resources
│   │       │       └── index.html
│   │       └── templates
│   │           ├── base.html
│   │           └── products.html
│   └── test
│       └── java
│           └── com
│               └── ecommerce
│                   └── ProductTest.java
├── pom.xml
└── README.md
```

## Features

- **Product Management**: Create, read, update, and delete products.
- **Web Interface**: A simple web interface to interact with the product management features.
- **Unit Testing**: Comprehensive tests to ensure the functionality of the application.

## Getting Started

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd quarkus-ecommerce
   ```

2. Build the project:
   ```bash
   ./mvnw clean package
   ```

3. Run the application:
   ```bash
   ./mvnw quarkus:dev
   ```

4. Access the application at `http://localhost:8080`.

## Dependencies

This project uses Maven for dependency management. The required dependencies are listed in the `pom.xml` file.

## License

This project is licensed under the MIT License. See the LICENSE file for more details.