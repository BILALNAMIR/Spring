# Mini Blog — API REST (Spring Boot)

Backend de un mini blog: un `User` puede publicar muchos `Post`.

## Requisitos

- JDK 17+
- Maven 3.8+ (o usa el wrapper `./mvnw` si lo generas)

## Arranque

```bash
mvn spring-boot:run
```

API en `http://localhost:8080`. Consola H2: `http://localhost:8080/h2-console`  
JDBC URL `jdbc:h2:mem:miniblog`, user `sa`, password vacío.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/users` | Crear usuario |
| GET | `/api/users` | Listar usuarios |
| GET | `/api/users/{id}` | Obtener usuario |
| DELETE | `/api/users/{id}` | Eliminar usuario |
| POST | `/api/posts` | Crear post |
| GET | `/api/posts` | Listar posts |
| GET | `/api/posts/{id}` | Obtener post |
| GET | `/api/posts/by-author/{authorId}` | Posts de un usuario |
| PUT | `/api/posts/{id}` | Editar post |
| DELETE | `/api/posts/{id}` | Eliminar post |

## Ejemplos

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"username":"ana_dev","email":"ana@example.com","password":"123456"}'

curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -d '{"title":"Mi primer post","content":"Hola mundo","authorId":1}'

curl http://localhost:8080/api/posts
```

## Tests

```bash
mvn test
```
