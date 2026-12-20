# PwerSQL

PwerSQL is a universal, cross-platform database management tool designed to manage multiple database systems through a unified interface.

It runs on major operating systems, including Windows, Linux, and macOS.

Built with a modular and extensible architecture, PwerSQL allows users and third-party developers to integrate new database systems through custom database interfaces and configuration files, without modifying the core application.

## Features

- **Cross-Platform** - Supports Windows, Linux, macOS, and other compatible operating systems.
- **Multi-Database** - Designed to support relational and NoSQL databases.
- **Extensible Architecture** - Integrate new database systems through custom adapters.
- **Unified Interface** - Manage different databases through JDBC API.
- **Modular Design** - Keep the core application independent of database implementations.
- **Plugin Support** - Allow third-party developers to extend database capabilities.
- **Custom Database Integration** - Define and implement interfaces for virtually any database system.

## Architecture

The project uses a modular, layered architecture to separate core functionality from database-specific implementations.

```text
+--------------------------------------+
|             User Interface           |
+--------------------------------------+
                  |
                  v
+--------------------------------------+
|              Core Engine             |
|                                      |
|  Connection Manager                  |
|  Query Manager                       |
|  Metadata Manager                    |
|  Database Registry                   |
+--------------------------------------+
                  |
                  v
+--------------------------------------+
|          Unified Database API        |
+--------------------------------------+
                  |
                  v
+--------------------------------------+
|           Database Adapters          |
|                                      |
|  MySQL                               |
|  PostgreSQL                          |
|  SQLite                              |
|  SQL Server                          |
|  Oracle                              |
|  Custom Adapters                     |
+--------------------------------------+
                  |
                  v
+--------------------------------------+
|            Database Systems          |
+--------------------------------------+
```

## Extensible Database Interface

One of the main goals of this project is to allow users to integrate virtually any database system.

Instead of building database-specific logic directly into the core application, each database is implemented through an independent adapter.

Users can add support for new database systems simply by adding a database configuration entry to `data/dbinfo.txt`, without modifying the core application.

| Parameter | Description | Example |
|---|---|---|
| `xx_name` | Unique database name | `MySQL` |
| `xx_user` | Database username | `root` |
| `xx_pwd` | Database password | `root` |
| `xx_driver` | JDBC driver class | `com.mysql.cj.jdbc.Driver` |
| `xx_jar` | JDBC driver JAR file path | `libs/mysql-connector-j-9.1.0.jar` |
| `xx_url` | JDBC connection URL | `jdbc:mysql://localhost:3306/` |
| `xx_db_name` | Database adapter implementation class | `com.jqtools.powersql.db.MySQLData` |


## License

To be determined.

---

## Project Vision

**One Tool. Multiple Databases. Unlimited Extensibility.**

A unified database management platform that works across operating systems and supports new database technologies through an open, extensible interface architecture.
