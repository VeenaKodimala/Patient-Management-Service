# Patient Management Service – PostgreSQL Database Synchronization

This document explains how to manually transfer the PostgreSQL database between two laptops using a backup file.

Docker containers, images, and database volumes are local to each laptop. Git synchronizes project files, but it does not synchronize a running container or its database records.

## 1. Configuration used in the commands

| Item | Value |
|---|---|
| PostgreSQL container name | `patient-service-db` |
| Database name | `db` |
| PostgreSQL container port | `5432` |
| Host port | `5000` |
| Backup file | `db.backup` |
| Backup format | PostgreSQL custom format |

In the commands below, replace `<DB_USER>` with the PostgreSQL username configured for your database. Replace `<DB_NAME>` with `db` if that is your database name.

## 2. Export the database from the laptop you are leaving

### Step 1 – Stop the Spring Boot application

Stop the application from IntelliJ so it is not changing database records while the backup is being created.

### Step 2 – Confirm that the PostgreSQL container is running

```bash
docker ps
```

Check that `patient-service-db` appears in the list.

### Step 3 – Create a database backup inside the container

```bash
docker exec patient-service-db pg_dump -U <DB_USER> -d <DB_NAME> -F c -f /tmp/db.backup
```

This creates the backup file at `/tmp/db.backup` inside the PostgreSQL container.

### Step 4 – Copy the backup from the container to your laptop

Run this command from your project root:

```bash
docker cp patient-service-db:/tmp/db.backup ./db.backup
```

The backup is now in your current project directory on Windows.

### Step 5 – Confirm that the backup file exists

In PowerShell:

```powershell
Get-Item .\db.backup
```

Check that the file exists and has a non-zero size.

### Step 6 – Transfer the backup to the other laptop

Transfer `db.backup` using an approved method, such as a USB drive or a secure shared folder.

Do not commit the backup or the PostgreSQL data directory to Git. Add these entries to `.gitignore` if appropriate:

```gitignore
db.backup
db-volumes/
```

Keep the previous known-good backup until the restore on the other laptop has been verified.

## 3. Import the database on the other laptop

### Step 1 – Get the latest project

Pull the latest project changes from Git and open the project in IntelliJ.

### Step 2 – Start Docker Desktop and PostgreSQL

Start Docker Desktop, then start the `patient-service-db` container using the Docker configuration in IntelliJ.

If the container does not yet exist on this laptop, create it using the project's Docker configuration first.

### Step 3 – Place the backup in the project root

Copy the transferred `db.backup` file into the project root on this laptop.

### Step 4 – Copy the backup into the PostgreSQL container

Run this command from the project root:

```bash
docker cp .\db.backup patient-service-db:/tmp/db.backup
```

### Step 5 – Restore the database

Stop the Spring Boot application before restoring.

```bash
docker exec patient-service-db pg_restore -U <DB_USER> -d <DB_NAME> --clean --if-exists --no-owner /tmp/db.backup
```

**Warning:** `--clean --if-exists` tells PostgreSQL to drop existing objects that are included in the backup before recreating them. Existing data on the receiving laptop that is not in the backup may be lost. If you need to preserve the receiving laptop's current database, take a separate backup before restoring.

Review the command output. If errors are reported, resolve them before continuing.

### Step 6 – Start and verify the application

Start the Spring Boot application from IntelliJ. Check the application logs and test the relevant APIs or database operations to confirm that the restored data is available.

## 4. When switching back to the first laptop

Repeat the same process in the opposite direction:

1. Stop Spring Boot on the laptop you are leaving.
2. Export the latest database using Section 2.
3. Transfer the new `db.backup` file to the other laptop.
4. Start PostgreSQL on that laptop.
5. Restore the backup using Section 3.
6. Start Spring Boot and verify the application.

Always export from the laptop that currently contains the latest database changes. Do not restore an older backup over a newer database.

## 5. Command explanations

### `docker ps`

Lists running Docker containers.

### `docker exec`

Runs a command inside an existing, running container.

Example:

```bash
docker exec patient-service-db ...
```

Here, `patient-service-db` is the container in which the command will run.

### `pg_dump`

PostgreSQL utility used to export a database into a backup.

| Keyword | Meaning |
|---|---|
| `-U <DB_USER>` | PostgreSQL username used to connect |
| `-d <DB_NAME>` | Database to export |
| `-F c` | Creates a custom-format backup, suitable for use with `pg_restore` |
| `-f /tmp/db.backup` | Writes the backup to this file path inside the container |

Full command:

```bash
docker exec patient-service-db pg_dump -U <DB_USER> -d <DB_NAME> -F c -f /tmp/db.backup
```

### `docker cp`

Copies files between your local machine and a Docker container.

**Copy from container to laptop:**

```bash
docker cp patient-service-db:/tmp/db.backup ./db.backup
```

- `patient-service-db:` identifies the container.
- `/tmp/db.backup` is the source file inside the container.
- `./db.backup` is the destination in the current local directory.
- `./` means the current directory.

**Copy from laptop to container:**

```bash
docker cp .\db.backup patient-service-db:/tmp/db.backup
```

- `.\db.backup` is the source file in the current Windows directory.
- `patient-service-db:/tmp/db.backup` is the destination inside the container.

### `pg_restore`

PostgreSQL utility used to restore a custom-format backup created by `pg_dump -F c`.

| Keyword | Meaning |
|---|---|
| `-U <DB_USER>` | PostgreSQL username used to connect |
| `-d <DB_NAME>` | Database into which the backup is restored |
| `--clean` | Drops database objects before recreating them |
| `--if-exists` | Avoids an error when an object to be dropped does not exist |
| `--no-owner` | Does not restore original object ownership commands |
| `/tmp/db.backup` | Backup file inside the container |

Full command:

```bash
docker exec patient-service-db pg_restore -U <DB_USER> -d <DB_NAME> --clean --if-exists --no-owner /tmp/db.backup
```

### `Get-Item`

PowerShell command that displays information about a file or directory.

```powershell
Get-Item .\db.backup
```

Use it to confirm that the backup file exists on your laptop.

## 6. Important precautions

- Stop the Spring Boot application before exporting or restoring.
- Always export from the laptop that has the latest database changes.
- Keep backups outside Git; do not commit database backups, passwords, or the `db-volumes` directory.
- Do not delete the `db-volumes` folder when recreating the PostgreSQL container unless you intentionally want to remove its persisted database files.
- Keep a copy of the previous backup until the new restore is verified.
- This procedure transfers a point-in-time copy; it does not merge changes made independently on both laptops.
- If both laptops have separate database changes, restoring one laptop's backup on the other can replace its existing objects and data.
- For repeatable development environments, use the same pinned PostgreSQL image version on both laptops rather than relying indefinitely on `postgres:latest`.
