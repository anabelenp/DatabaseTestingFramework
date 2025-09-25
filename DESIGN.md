# Database Testing Framework Design

## Architecture Overview

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│   Test Classes  │───▶│   BaseDbTest     │───▶│ DatabaseContainer│
│                 │    │                  │    │                 │
│ - PostgreSQLTest│    │ - Setup/Teardown │    │ - PostgreSQL    │
│ - MySQLTest     │    │ - Transactions   │    │ - MySQL         │
│ - IntegrationTest│    │ - Data Seeding   │    │ - MongoDB       │
└─────────────────┘    └──────────────────┘    └─────────────────┘
         │                       │                       │
         │              ┌──────────────────┐            │
         └─────────────▶│ TestDataManager  │◀───────────┘
                        │                  │
                        │ - DBUnit         │
                        │ - Data Seeding   │
                        │ - Cleanup        │
                        └──────────────────┘
```

## Core Components

### BaseDbTest
**Purpose**: Abstract base class providing common test infrastructure

**Responsibilities**:
- Database container lifecycle management
- Transaction setup and rollback
- Test data seeding and cleanup
- Connection management

**Key Methods**:
```java
protected abstract DatabaseType getDatabaseType();
protected abstract String getTestDataPath();
void setupDatabase() throws Exception;
void setupTestData() throws Exception;
void cleanupTestData() throws Exception;
```

### DatabaseContainer
**Purpose**: Testcontainers wrapper for different database types

**Responsibilities**:
- Container creation and management
- Connection string generation
- Database-specific configuration

**Supported Databases**:
- PostgreSQL (port 5432)
- MySQL (port 3306) 
- MongoDB (port 27017)

### TestDataManager
**Purpose**: Test data lifecycle management using DBUnit

**Responsibilities**:
- XML dataset loading
- Data seeding (CLEAN_INSERT)
- Data cleanup (DELETE_ALL)
- Transaction management

### FlywayMigrator
**Purpose**: Database schema migration utility

**Responsibilities**:
- Schema version management
- Migration script execution
- Database initialization

## Data Flow

### Test Execution Flow
1. **Setup Phase**
   - Start database container
   - Run Flyway migrations
   - Establish database connection
   - Enable transaction mode

2. **Test Phase**
   - Seed test data from XML
   - Execute test logic
   - Perform assertions

3. **Cleanup Phase**
   - Rollback transaction
   - Clean test data
   - Close connections
   - Stop container

### Transaction Management
```
┌─────────────┐    ┌──────────────┐    ┌─────────────┐
│ Test Start  │───▶│ Begin Trans  │───▶│ Seed Data   │
└─────────────┘    └──────────────┘    └─────────────┘
                            │                   │
┌─────────────┐    ┌──────────────┐    ┌─────────────┐
│ Test End    │◀───│ Rollback     │◀───│ Execute Test│
└─────────────┘    └──────────────┘    └─────────────┘
```

## Design Patterns

### Template Method Pattern
- `BaseDbTest` defines test execution template
- Subclasses implement database type and data path
- Common setup/teardown logic centralized

### Factory Pattern
- `DatabaseContainer` creates appropriate container type
- Database-specific configuration encapsulated
- Easy extension for new database types

### Strategy Pattern
- Different database types handled via enum
- Pluggable database implementations
- Runtime database selection

## Configuration Management

### Database Configuration
```java
public enum DatabaseType {
    POSTGRESQL("org.postgresql.Driver", "postgresql"),
    MYSQL("com.mysql.cj.jdbc.Driver", "mysql"),
    MONGODB("mongodb", "mongodb");
}
```

### Test Data Configuration
- XML datasets in `src/test/resources/test-data/`
- DBUnit format for structured data
- Automatic loading via classpath

### Migration Configuration
- SQL scripts in `src/test/resources/db/migration/`
- Flyway naming convention (V1__Description.sql)
- Automatic execution on container startup

## Parallel Execution Design

### Thread Safety
- Each test class gets isolated container
- Separate database connections per thread
- Transaction isolation prevents data conflicts

### Resource Management
- Container lifecycle tied to test class
- Connection pooling not required for tests
- Automatic cleanup on test completion

## Extension Points

### Adding New Database Types
1. Add enum value to `DatabaseType`
2. Implement container creation in `DatabaseContainer`
3. Add driver dependency to POM
4. Create test class extending `BaseDbTest`

### Custom Test Data Formats
1. Extend `TestDataManager`
2. Implement custom dataset loaders
3. Override data seeding methods

### Integration with Other Frameworks
1. Implement framework-specific base classes
2. Adapt connection management
3. Integrate with framework lifecycle hooks