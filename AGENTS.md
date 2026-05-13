# AGENTS.md - LibraryAPI Development Guide

## Project Overview

**LibraryAPI** is a Spring Boot 3.3.1 (Java 21) REST API for managing a library catalog. It uses PostgreSQL for persistence with JPA/Hibernate ORM and follows a clean layered architecture: Model → Repository → (Service Layer - to be added) → REST Controllers (to be added).

## Architecture & Data Flow

### Current Structure
- **Models** (`com.github.cleosilva.libraryapi.model`): JPA `@Entity` classes using Lombok annotations
  - `Autor` (Author): Has one-to-many relationship with `Livro`
  - `Livro` (Book): Belongs to one `Autor` via `@ManyToOne`
  - `GeneroLivro`: Enum with 6 book genres (FICCAO_CIENTIFICA, FANTASIA, TERROR, ROMANCE, AVENTURA, BIOGRAFIA)
  
- **Repositories** (`com.github.cleosilva.libraryapi.repository`): Spring Data JPA interfaces
  - `AutorRepository` and `LivroRepository` extend `JpaRepository<Entity, UUID>`
  - Use UUID as primary key (strategy = GenerationType.IDENTITY)
  - Currently provide only CRUD operations via JpaRepository

- **Configuration** (`com.github.cleosilva.libraryapi.config`):
  - `DataBaseConfiguration` provides HikariCP connection pooling bean
  - Uses `@Value` to inject datasource properties from `application.yml`
  - Pool configured for 10 max connections, 1 minimum idle connection
  
- **PostgreSQL Database**: Automatic schema creation via Hibernate `ddl-auto: update`
  - `autor` table: UUID id, nome, data_nascimento, nacionalidade
  - `livro` table: UUID id, isbn, titulo, data_publicacao, genero, preco, FK id_autor

### Key Design Patterns Observed

1. **Lombok Usage**: 
   - `Autor` uses `@Getter`, `@Setter`, `@ToString` (granular control)
   - `Livro` uses `@Data` (generates getters, setters, equals, hashCode, toString)
   - Always annotate `@Entity` classes for persistence

2. **JPA Annotations**:
   - UUID primary keys with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
   - All columns explicitly mapped with `@Column(name = "db_name", length, nullable, precision/scale)`
   - Relationship comments in code document mapping intent (e.g., "muitos livros para um autor")

3. **Application Bootstrap**:
   - `Application.java` calls `exemploSalvarRegistro()` on startup to demonstrate persistence
   - This is for teaching purposes; production code should remove or use a CommandLineRunner

## Critical Developer Workflows

### Build & Run
```bash
# Compile and package
./mvnw clean package

# Run application (connects to PostgreSQL at localhost:5433/library)
./mvnw spring-boot:run

# Database must be running:
# PostgreSQL: localhost:5433, user: postgres, password: postgres
```

### Database Setup
- Pre-create PostgreSQL database named `library` on port 5433
- Run SQL commands from `comandos-sql.txt` if Hibernate `ddl-auto: update` doesn't fully initialize
- UUID columns require no manual generation (Hibernate/PostgreSQL handle it)

### Testing
- Base test class: `ApplicationTests` uses `@SpringBootTest`
- Currently only context load test; expand with `@DataJpaTest` for repository tests
- Ensure PostgreSQL is running during test execution

### Development Tips
- **SQL Logging**: `show-sql: true` in `application.yml` prints all Hibernate queries to console
- **Port Configuration**: Connection pool timeout and lifetime are hardcoded in `DataBaseConfiguration` 
- **Relationship Navigation**: Test both directions of Autor↔Livro relationship when adding queries

## Project-Specific Conventions

### Naming Conventions
- **Portuguese**: Domain entities and UI strings use Portuguese (Autor, Livro, Genero)
- **English**: Java package structure and code comments are in Portuguese; follow this for consistency
- **Database**: Table/column names are snake_case Portuguese (e.g., `data_nascimento`, `id_autor`)

### New Feature Integration Points

1. **Adding Custom Queries**: 
   - Extend repository interfaces with `@Query` annotated methods
   - Example: `@Query("SELECT a FROM Autor a WHERE a.nome LIKE :nome") List<Autor> findByNome(@Param("nome") String nome);`

2. **Adding REST Endpoints**:
   - Create `com.github.cleosilva.libraryapi.controller` package (follows Spring convention)
   - Inject repositories via constructor (`@RequiredArgsConstructor` + `private final AutorRepository autorRepository;`)
   - Map endpoints: `/autores`, `/livros` with standard CRUD operations

3. **Extending Services**:
   - Layer not yet present; create `com.github.cleosilva.libraryapi.service` for business logic
   - Services should handle transactions via `@Transactional` and call repositories

### External Dependencies
- **Spring Boot**: Data JPA, Test modules auto-configured
- **Lombok**: Annotation processor configured in maven-compiler-plugin; required at compile-time
- **PostgreSQL Driver**: Runtime scope; included automatically
- **HikariCP**: Bundled with Spring Boot; explicit configuration in `DataBaseConfiguration`

### Build-Time Details
- Maven 3.x (using maven-wrapper)
- Java 21 required (`<java.version>21</java.version>`)
- Lombok annotation processors explicitly configured in compiler plugin executions (both compile and testCompile phases)
- Spring Boot JAR packaging excludes Lombok from final artifact

## Implementation Checklist for New Features

When adding new models/repositories:
1. ✅ Create `@Entity` class in `model` package with Lombok annotations
2. ✅ Use UUID with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
3. ✅ Explicitly map all columns with `@Column` (name, length, nullable, precision)
4. ✅ Document relationships in code comments (cardinality direction)
5. ✅ Create repository extending `JpaRepository<Entity, UUID>`
6. ✅ Add integration test in `ApplicationTests` to verify persistence
7. ✅ Update `comandos-sql.txt` with corresponding SQL DDL

## Quick Reference: File Locations

| Purpose | Location |
|---------|----------|
| Entity Models | `src/main/java/com/github/cleosilva/libraryapi/model/` |
| Repository Interfaces | `src/main/java/com/github/cleosilva/libraryapi/repository/` |
| Configuration | `src/main/java/com/github/cleosilva/libraryapi/config/` |
| Controllers (to add) | `src/main/java/com/github/cleosilva/libraryapi/controller/` |
| Services (to add) | `src/main/java/com/github/cleosilva/libraryapi/service/` |
| Properties | `src/main/resources/application.yml` |
| Database Setup | `comandos-sql.txt` |

