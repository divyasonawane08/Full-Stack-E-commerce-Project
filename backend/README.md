# E-Commerce Backend

Spring Boot backend for an e-commerce application with:

- Authentication with bearer token login
- Product CRUD
- Cart operations
- Order storage
- MySQL database support

## Requirements

- Java 17
- MySQL 8+
- Maven only for development/building on your machine

## Configuration

Edit `src/main/resources/application.properties`:

- `spring.datasource.username`
- `spring.datasource.password`
- `spring.datasource.url` if your database name changes
- `app.jwt.secret` for your own token secret

## Build

```powershell
cd e:\E-Commerce\backend
..\tools\apache-maven-3.9.9\bin\mvn.cmd -o -DskipTests package
```

## Run

```powershell
cd e:\E-Commerce\backend
..\tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run
```

If you are sharing the backend with a client, build it first and then give them the whole `backend` folder including `target`. They can then run:

```powershell
cd e:\path\to\backend
run-backend.cmd
```

That path only requires Java and the packaged jar. No Maven setup is needed on the client machine.

## API Overview

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Products

- `GET /api/products`
- `POST /api/products`
- `GET /api/products/{id}`
- `DELETE /api/products/{id}`

### Cart

- `GET /api/cart/user/{username}`
- `POST /api/cart/add?username=...&productId=...&qty=...`

### Orders

- `GET /api/orders`
- `POST /api/orders`

## Notes

- Login and register return a bearer token.
- Send the token with `Authorization: Bearer <token>` for protected endpoints.
- The project currently uses a lightweight HMAC-based token implementation so it can build offline without extra JWT dependencies.
