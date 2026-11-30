# Books Management System

Spring Boot API for a library-style books management system. The first implemented feature is the book catalog. See [REQUIREMENTS.md](REQUIREMENTS.md) for the full development checklist.

See [DATABASE_SETUP.md](DATABASE_SETUP.md) for connecting to the shared Neon PostgreSQL database.

## Run locally

Use Java 21 and Maven. By default, the application uses the team's shared Neon PostgreSQL database. Set `DB_PASSWORD` before starting it; the JDBC URL and username are configured in `src/main/resources/application.properties`.

| Variable | Value |
| --- | --- |
| `DB_PASSWORD` | Database password |

On Windows PowerShell, set it for the current terminal session:

```powershell
$securePassword = Read-Host "Neon database password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
.\mvnw.cmd spring-boot:run
```

Each teammate should configure the same database credentials in their own environment. Do not commit credentials to the repository; share them privately or through a team secrets manager. Hibernate creates or updates the schema at startup.

To run the API locally with temporary H2 data instead, start it with the `h2` profile:

```powershell
$env:SPRING_PROFILES_ACTIVE = "h2"
.\mvnw.cmd spring-boot:run
```

H2 data is isolated from Neon and is discarded when the application stops. After stopping the app, clear the profile before a normal Neon run:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE
```

```sh
mvn spring-boot:run
```

Run the tests with:

```sh
mvn test
```

The tests use an in-memory H2 database, so they do not require access to the shared PostgreSQL database.

## Book API

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/books` | Create a book (`201 Created`) |
| `GET` | `/api/books/{id}` | Get a book (`404` if missing) |
| `GET` | `/api/books` | List or search books |
| `PUT` | `/api/books/{id}` | Replace a book's details |
| `DELETE` | `/api/books/{id}` | Delete a book (`204 No Content`) |

For `POST` and `PUT`, send JSON with required `title`, `author`, and `isbn`. You can also include optional `description` (up to 2,000 characters), `publisher` (up to 255 characters), `publicationYear` (a positive number), and `genre` (up to 100 characters). Omitted or blank optional text fields are stored as `null`. `PUT` replaces the full book, so omitting an existing optional field clears it. ISBN-10 and ISBN-13 values are accepted with or without spaces and hyphens; they must have a valid check digit. Stored ISBNs are normalized to digits, or digits plus `X` for ISBN-10.

```sh
curl -i -X POST http://localhost:8080/api/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"Effective Java","author":"Joshua Bloch","isbn":"978-0-13-468599-1","publisher":"Addison-Wesley","publicationYear":2018,"genre":"Programming","description":"Practical Java advice"}'
```

Use `q` to search title, author, and ISBN. Results are paginated; the default page is `0` and default size is `20`. The maximum size is `100`. Sort by `id`, `title`, `author`, `isbn`, `publisher`, `publicationYear`, or `genre`.

```sh
curl 'http://localhost:8080/api/books?q=java&page=0&size=10&sort=title,asc'
```

The list response contains `content`, `page`, `size`, `totalElements`, and `totalPages`. Validation and missing-book errors use `application/problem+json`. ISBN uniqueness and access controls have not been decided or implemented yet.
