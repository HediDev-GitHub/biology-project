# BioLab Manager

BioLab Manager is a Java desktop application for managing biological laboratory
records. It allows laboratory personnel to register patients and technicians,
record biological measurements, and browse each patient's measurement history
through a graphical interface backed by a database — an embedded SQLite file
by default (no setup needed), or MySQL when `config/db.properties` is present.

> **Educational project disclaimer:** BioLab Manager was developed as part of a
> university Object-Oriented Programming course. It is a laboratory *record
> management* tool for learning purposes, **not** a certified medical
> diagnostic system. It does not provide medical diagnoses or clinical
> decision-making. All data shown in screenshots is fictional.

## Table of Contents

- [Run It Instantly (No Setup)](#run-it-instantly-no-setup)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [UML Class Diagram](#uml-class-diagram)
- [Project Structure](#project-structure)
- [Database Configuration](#database-configuration)
- [Installation](#installation)
- [How to Run](#how-to-run)
- [Screenshots](#screenshots)
- [Development Roadmap](#development-roadmap)
- [OOP Concepts Demonstrated](#oop-concepts-demonstrated)
- [Security and Privacy](#security-and-privacy)
- [Testing and Verification](#testing-and-verification)
- [Author](#author)
- [License](#license)

## Run It Instantly (No Setup)

For people who should not have to install Java or a database server, use a
self-contained bundle. It includes a Java runtime and an embedded SQLite
database that is created automatically on first launch — no configuration,
no accounts, no command line.

- **Windows:** download `BioLabManager-Windows.zip`, extract it anywhere
  (e.g. the Desktop), and double-click **`BioLabManager.exe`**.
- **Ubuntu/Linux:** download `BioLabManager-Linux.tar.gz`, extract it, and
  run `./BioLabManager/BioLabManager` (if your file manager blocks it, run
  `chmod +x BioLabManager/BioLabManager` once in a terminal). The `./run.sh`
  script in this repository does the same and can also download a portable
  Java runtime if none is installed.
- **Anywhere with Java 17:** `java -jar BioLabManager.jar`.

Your records are stored in a `data` folder **next to the app**
(`data\biolab.db` on Windows). Moving the whole extracted folder moves your
data with it; to back up, copy that `data` folder.

### How your data is handled (no database setup anywhere)

- **Nothing to install or configure.** There is no database server, account,
  password, or settings file for bundled-app users to worry about. On the
  very first launch the app automatically creates its database file and
  tables; after that it just opens them like any other file.
- **Keep the whole folder together.** Always move, copy, or back up the
  entire `BioLabManager` folder — not just `BioLabManager.exe`. The exe alone
  has no records in it. Each extracted copy has its **own separate database**
  (extracting the zip twice creates two independent apps whose data does not
  sync), so use one folder as "the" app.
- **Extract to a writable place** such as the Desktop, Documents, or home
  folder — not `C:\Program Files`, where Windows forbids apps from creating
  their `data` folder. If the app cannot create its database it tells you so
  at startup instead of failing silently.
- **Back up:** close the app and copy the `data` folder somewhere safe.
  **Restore:** close the app and put that `data` folder back next to the app.
- **Deleting the folder deletes the records** — the database is that one file
  (`data\biolab.db`), so treat the folder like a precious document.

To build these bundles yourself you need a JDK 17, then run
`build-windows.bat` (Windows) or `./build-linux.sh` (Ubuntu; run
`chmod +x build-linux.sh run.sh` once first). They compile
the app and produce `dist\BioLabManager\` (plus `BioLabManager-Windows.zip`),
`dist/BioLabManager/` (plus `BioLabManager-Linux.tar.gz`), and the portable
`dist/BioLabManager.jar`. The double-click launchers are `run.bat` and
`./run.sh`.

> The embedded database is only the default for instant use. If
> `config/db.properties` exists next to the app, BioLab Manager keeps using
> MySQL exactly as described in [Database Configuration](#database-configuration)
> below.

## Features

Implemented features:

- **Patient management** — register patients, list them in a table, view full
  details (including computed age), delete patients, and search by name or
  phone number.
- **Technician management** — register technicians with a specialization,
  list them, view details, delete them, and search by name or specialization.
- **Measurement management** — record a measurement for a selected patient by
  a selected technician, choosing a measurement type, value, unit, and
  optional notes. Each patient has a browsable measurement history that can
  be filtered by measurement type.
- **Validation** — required fields, a date of birth that cannot be in the
  future, phone numbers containing at least 7 digits, and positive
  measurement values are checked in the service layer before anything is
  saved. Measurements can only be recorded for patients and technicians that
  exist.
- **Database persistence** — all records are stored through JDBC prepared
  statements, with foreign keys keeping measurements attached to their patient
  and technician. The bundled apps use an embedded SQLite file automatically;
  with a `config/db.properties` present, the same code uses MySQL instead (see
  [Run It Instantly](#run-it-instantly-no-setup) and
  [Database Configuration](#database-configuration)).

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Programming language |
| Java Swing | Desktop graphical interface (Event Dispatch Thread) |
| MySQL | Relational database (optional developer mode, see below) |
| SQLite (embedded) | Default database for the instant-run bundles — one auto-created file, no server |
| JDBC (MySQL Connector/J + SQLite JDBC) | Database connectivity |
| PlantUML | UML class diagrams |
| Git / GitHub | Version control and hosting |
| IntelliJ IDEA | Development environment |

The project is a plain Java project: **no Maven, no Gradle, no frameworks**
(no Spring, no Hibernate, no JavaFX). Only the standard library plus the
MySQL Connector/J and SQLite JDBC drivers is used.

## Architecture

BioLab Manager uses a simple layered architecture. Each layer only depends on
the layer below it, and the service layer depends on repository *interfaces*,
never on SQL classes directly.

```
Swing Panels (ui)  -->  LabService (service)  -->  Repository interfaces (repository)
                                                          |
                                               MySQL implementations (repository.mysql)
                                                           |
                                               DatabaseConnection (database) --> MySQL or embedded SQLite
Model classes (model) are shared by every layer and contain no Swing or SQL code.
```

| Layer | Responsibility |
|---|---|
| `model` | Domain entities: `Person`, `Patient`, `Technician`, `Measurement`, `MeasurementType`. Plain data with getters — no Swing, no SQL. |
| `repository` | Interfaces defining CRUD contracts (`PatientRepository`, `TechnicianRepository`, `MeasurementRepository`). |
| `repository.mysql` | JDBC/MySQL implementations of the interfaces using `PreparedStatement` and try-with-resources. |
| `service` | `LabService`: business rules, validation, and coordination of repositories. Swing code never talks to the database directly. |
| `database` | `DatabaseConnection`: MySQL connections from a local properties file when `config/db.properties` exists; otherwise an embedded SQLite database (`data/biolab.db` next to the app) created automatically on first run. |
| `ui` | `MainFrame` dashboard plus `PatientPanel`, `TechnicianPanel`, `MeasurementPanel`. Panels only call `LabService`. |
| `Main` | Entry point: wires the MySQL repositories into `LabService` and shows the window on the EDT. |

## UML Class Diagram

The class diagram source is available at
[`docs/class-diagram.puml`](docs/class-diagram.puml) (PlantUML). Render it
with any PlantUML tool (for example the PlantUML extension in your IDE or an
online PlantUML editor) or open it in StarUML-compatible notation. A rendered
4K PNG is available at
[`docs/class-diagram-3840x2160.png`](docs/class-diagram-3840x2160.png):

![BioLab Manager class diagram](docs/class-diagram-3840x2160.png)

It shows:

- abstract `Person` with `Patient` and `Technician` subclasses,
- `Measurement` associated with exactly one patient and one technician,
- the `MeasurementType` enum,
- the three repository interfaces, and
- `LabService` depending on those interfaces.

## Project Structure

```
biology-project/
├── README.md
├── LICENSE
├── .gitignore
├── run.bat / run.sh              (double-click / one-command launchers)
├── build-windows.bat             (builds the Windows bundle + zip)
├── build-linux.sh                (builds the Ubuntu bundle + tar.gz)
├── docs/
│   ├── class-diagram.puml
│   ├── class-diagram-3840x2160.png   (rendered class diagram, 4K)
│   └── screenshots/            (patients.png, technicians.png, measurements.png)
├── lib/
│   └── mysql-connector-j.jar   (downloaded locally, see Installation)
├── database/
│   └── schema.sql
├── config/
│   └── db.properties.example   (copy to db.properties; never commit db.properties)
└── src/
    └── com/
        └── endlosoft/
            └── biolab/
                ├── Main.java
                ├── model/
                │   ├── Person.java
                │   ├── Patient.java
                │   ├── Technician.java
                │   ├── Measurement.java
                │   └── MeasurementType.java
                ├── repository/
                │   ├── PatientRepository.java
                │   ├── TechnicianRepository.java
                │   ├── MeasurementRepository.java
                │   └── mysql/
                │       ├── MySQLPatientRepository.java
                │       ├── MySQLTechnicianRepository.java
                │       └── MySQLMeasurementRepository.java
                ├── service/
                │   └── LabService.java
                ├── database/
                │   └── DatabaseConnection.java
                └── ui/
                    ├── UiStyle.java
                    ├── MainFrame.java
                    ├── PatientPanel.java
                    ├── TechnicianPanel.java
                    └── MeasurementPanel.java
```

## Database Configuration

> **Bundled-app users: skip this whole section.** The instant-run bundles use
> an embedded SQLite database that the app creates and manages by itself —
> nobody needs to install a database server or write any configuration. This
> section is only for the optional MySQL/developer setup, which is used
> automatically whenever a `config/db.properties` file exists next to the app.

1. **Install MySQL Server** (e.g. from
   [dev.mysql.com](https://dev.mysql.com/downloads/mysql/)) and start the
   MySQL service. MySQL Workbench is a convenient graphical tool.
2. **Create the database and tables** by executing
   [`database/schema.sql`](database/schema.sql). It creates the
   `biolab_manager` database and three tables (`patients`, `technicians`,
   `measurements`) with primary keys, foreign keys, and `NOT NULL`
   constraints. Options:
   - MySQL Workbench: open `schema.sql` and run the whole script.
   - Command line (PowerShell):
     `cmd /c "mysql -u root -p < database\schema.sql"`
3. **Configure credentials locally.** Copy the example file and fill in your
   own values:

   ```powershell
   Copy-Item config/db.properties.example config/db.properties
   ```

   `config/db.properties` looks like:

   ```properties
   db.url=jdbc:mysql://localhost:3306/biolab_manager
   db.user=your_mysql_user
   db.password=your_mysql_password
   ```

   `db.properties` is excluded from Git via `.gitignore`. Never commit real
   credentials.

## Installation

> Just want to use the app? Skip this section and follow
> [Run It Instantly](#run-it-instantly-no-setup) instead — no Java, database,
> or configuration needed. The steps below are for running from source.

1. Clone the repository:

   ```bash
   git clone https://github.com/HediDev-GitHub/biology-project.git
   ```

2. Make sure you use **Java 17** (`java -version` should report 17.x). In
   IntelliJ IDEA, set the project SDK to a Java 17 JDK under
   *File → Project Structure → Project → SDK*, and mark the `src` folder as a
   Sources Root if needed.

3. **Add the MySQL JDBC driver.** Download *MySQL Connector/J* from
   [dev.mysql.com](https://dev.mysql.com/downloads/connector/j/) (platform
   independent ZIP), then either:
   - place `mysql-connector-j.jar` in the `lib/` folder and add it to the
     classpath (see *How to Run*), or
   - in IntelliJ IDEA: *File → Project Structure → Libraries → + → Java* and
     select the jar.

4. *(Optional, MySQL mode only)* Create the database and
   `config/db.properties` as described in
   [Database Configuration](#database-configuration). Without
   `config/db.properties` the app falls back to its embedded SQLite database
   and still runs — the SQLite driver (step 3's equivalent,
   `lib/sqlite-jdbc-3.40.1.0.jar`, also downloadable from Maven Central) must
   be on the classpath instead.

## How to Run

Compile from the project root (PowerShell):

```powershell
$files = Get-ChildItem -Recurse -Path "src" -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
```

Run the application from the project root (adjust the jar file name to the
version you downloaded). With `config/db.properties` present this uses MySQL;
without it, put the SQLite driver on the classpath and the embedded database
is used:

```powershell
# MySQL mode
java -cp "out;lib/mysql-connector-j.jar" com.endlosoft.biolab.Main
# Embedded SQLite mode (no database setup)
java -cp "out;lib/sqlite-jdbc-3.40.1.0.jar" com.endlosoft.biolab.Main
```

Or simply double-click `run.bat` / run `./run.sh` in the project root.

In IntelliJ IDEA, run the `com.endlosoft.biolab.Main` main class with the
driver on the module classpath instead.

Common startup problems:

- *"Could not create data directory"* — the embedded database cannot be
  created next to the app. Move the app folder to a writable location
  (Desktop, Documents, home folder) — not `C:\Program Files`.
- *"No suitable driver found"* — the JDBC driver for the selected mode
  (MySQL Connector/J, or the SQLite driver for embedded mode) is not on the
  classpath.
- *"Communications link failure"* (MySQL mode only) — the MySQL server is not
  running, or the URL/host/port in `db.properties` is wrong.

## Screenshots

All screenshots use fictional data created for demonstration. They show the
three main panels of the application:

**Patients**

![Patients panel](docs/screenshots/patients.png)

**Technicians**

![Technicians panel](docs/screenshots/technicians.png)

**Measurements**

![Measurements panel](docs/screenshots/measurements.png)

## Development Roadmap

Completed iterations:

- [x] **Iteration 1 — UML and core OOP foundation:** class diagram, model
  classes, repository interfaces, database connection, MySQL schema.
- [x] **Iteration 2 — Repositories and business logic:** MySQL repository
  implementations and `LabService` with validation.
- [x] **Iteration 3 — Swing graphical interface:** `MainFrame` dashboard with
  patient, technician, and measurement panels.
- [x] **Iteration 4 — Finalization and polish:** search/filter improvements,
  validation and error-message polish, screenshots, and this README.

Possible future features (currently **not** implemented, listed for planning
only):

- Export laboratory reports (e.g. PDF/CSV)
- User authentication and role-based access
- Network-based multi-workstation access
- Advanced filtering and additional measurement types

## OOP Concepts Demonstrated

| Concept | Where it appears |
|---|---|
| Classes and objects | Every class in `model`, `service`, `ui` |
| Encapsulation | Private fields in `Person`, `Patient`, `Technician`, `Measurement` with public getters only |
| Inheritance | `Patient extends Person`, `Technician extends Person` |
| Abstract classes | `abstract class Person` — a person alone is never instantiated |
| `super` keyword | `Patient`/`Technician` constructors call `super(...)` to initialise name and phone |
| Polymorphism | `LabService` works with repository *interfaces*; the same service can run against MySQL repositories or in-memory test doubles |
| Abstraction | `PatientRepository`, `TechnicianRepository`, `MeasurementRepository` interfaces hide all SQL |
| Interfaces | The three repository interfaces and their MySQL implementations |
| Collections | `List<Patient>`, `List<Technician>`, `List<Measurement>`, `Map<Integer, String>` in the measurement panel |
| Associations | A patient has many measurements; each measurement references one patient and one technician by id |
| Enum | `MeasurementType` restricts measurement kinds to a fixed set of constants |
| Exception handling | `IllegalArgumentException` for validation in `LabService`; database failures wrapped with context in repositories, shown as dialogs in the UI |

## Security and Privacy

- All SQL uses `PreparedStatement` with bound parameters; user input is never
  concatenated into SQL statements.
- Database credentials live only in the local `config/db.properties`, which
  is gitignored. The committed `db.properties.example` contains placeholders
  only.
- Use a dedicated MySQL user with permission only on the `biolab_manager`
  database instead of the root account.
- This is an educational project: do not enter real patient information.
  Screenshots and any test data must use fictional people.

## Testing and Verification

- Compile check (Java 17):

  ```powershell
  $files = Get-ChildItem -Recurse -Path "src" -Filter *.java | ForEach-Object { $_.FullName }
  javac -d out $files
  ```

- Service logic can be exercised independently of Swing by constructing a
  `LabService` with in-memory implementations of the repository interfaces.
- Database/foreign-key behaviour to verify on a configured MySQL instance:
  1. Register a patient and a technician, then record a measurement — it
     appears in that patient's history.
  2. Recording a measurement for a non-existent patient/technician id is
     rejected by `LabService` before reaching the database.
  3. Inserting a measurement row with an unknown `patient_id` directly in SQL
     fails because of the foreign key constraint.
  4. Deleting a patient also deletes their measurements (`ON DELETE CASCADE`).
  5. Deleting a technician who still has measurements is rejected by the
     foreign key.

## Author

Developed by [HediDev-GitHub](https://github.com/HediDev-GitHub) as part of a
university Object-Oriented Programming course.

Repository: <https://github.com/HediDev-GitHub/biology-project>

## License

This project is licensed under the MIT License — see the
[LICENSE](LICENSE) file for details.
