# Shared Database Setup

This project uses a shared Neon PostgreSQL database for local application runs. Changes made by one team member are visible to everyone using the same database, so take care when creating or deleting records.

The Neon database is the default for `spring-boot:run`. For temporary local data and Postman testing, use the separate H2 profile described below; it does not connect to Neon.

## Connection details

The host, database name, and role are configured in `src/main/resources/application.properties`:

| Setting | Value |
| --- | --- |
| Host | `ep-withered-sound-bd9nslv3-pooler.c-8.us-east-2.aws.neon.tech` |
| Database | `neondb` |
| Role / username | `neondb_owner` |

The password is not stored in the repository. Each developer must set it as the `DB_PASSWORD` environment variable.

## Get or reset the password

1. Sign in to the team's Neon project.
2. Open **Connect**, select the `production` branch, the `neondb` database, and the `neondb_owner` role.
3. Use **Show password** to view the current password. If it is unavailable, use **Reset password** and securely share the new password with authorized teammates.

Treat the password as a secret. Do not commit it, put it in a source file, or post it in chat or an issue. Anyone with this shared owner-role password may be able to modify or delete shared data; share it only with trusted team members.

## Run the application on Windows

Open PowerShell in the repository root. Enter the password without echoing it to the terminal, then start Spring Boot:

```powershell
$securePassword = Read-Host "Neon database password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
.\mvnw.cmd spring-boot:run
```

The environment variable applies to this PowerShell session. Repeat these steps in a new terminal session. When finished, clear it with:

```powershell
Remove-Item Env:DB_PASSWORD
```

Hibernate creates or updates the application's tables when the app connects. The database is shared, but each developer runs the API on their own machine at `http://localhost:8080`.

## Run with temporary H2 data

To run the API locally without changing the shared Neon database, activate the `h2` profile:

```powershell
$env:SPRING_PROFILES_ACTIVE = "h2"
.\mvnw.cmd spring-boot:run
```

Use Postman against `http://localhost:8080` as usual. This profile uses an in-memory database; data is discarded when the app stops. After stopping the app, remove the profile variable before starting the default Neon configuration:

```powershell
Remove-Item Env:SPRING_PROFILES_ACTIVE
```

## Tests

Tests use the in-memory H2 database configured in `src/test/resources/application.properties`; they do not read or modify the shared Neon database. Run them with:

```powershell
.\mvnw.cmd clean install
```

## Troubleshooting

- **Missing `DB_PASSWORD`:** Set the variable in the same PowerShell session used to launch the app.
- **Authentication failure:** Confirm the selected Neon role and branch, then check whether the role password was reset.
- **Connection failure:** Confirm the Neon project is available and the host/database values in `src/main/resources/application.properties` match the project's **Connect** details.
- **Unexpected shared records:** The local application connects to the common database, not a private local database. Coordinate before deleting or changing shared data.
