# GymBro Development Guide

## Project Overview

GymBro is a Spring Boot 3.4.2 gym management system (BFit) with the following tech stack:

- **Backend**: Spring Boot 3.4.2 (Java 17)
- **ORM**: Spring Data JPA (Hibernate)
- **Database**: MySQL (localhost:3306, database: `mygym`)
- **Security**: Spring Security (form login, BCrypt)
- **Frontend**: Thymeleaf + Bootstrap 5.2.3
- **Build**: Maven

## Project Structure

```
src/main/java/com/example/
├── controller/          # HTTP request handlers
├── model/               # JPA entities
├── repository/          # Data access layer
├── service/             # Business logic
├── configuration/       # Spring configuration
└── DTO/                 # Data transfer objects

src/main/resources/
├── templates/           # Thymeleaf HTML templates
├── static/
│   ├── css/            # Stylesheet files
│   ├── js/             # JavaScript files
│   └── images/         # Image assets
└── application.properties  # Configuration
```

## Code Standards

### Java Code

1. **Naming Conventions**
   - Classes: PascalCase (e.g., `UserController`, `UserService`)
   - Methods: camelCase (e.g., `getUserById`, `saveUser`)
   - Constants: UPPER_SNAKE_CASE
   - Variables: camelCase

2. **Clean Code Practices**
   - Remove commented-out code
   - Remove unused imports
   - Use meaningful variable names
   - Keep methods small and focused
   - DRY (Don't Repeat Yourself)

3. **Spring Best Practices**
   - Use constructor injection over `@Autowired` on fields
   - Use `final` keyword for dependencies
   - Keep controllers thin (delegate to services)
   - Use appropriate HTTP methods (GET, POST, PUT, DELETE, PATCH)

### Frontend Code

#### HTML/Thymeleaf
- Use semantic HTML5 elements
- Keep comments in English
- Use Bootstrap utility classes for styling
- Add `th:href` and `th:action` for dynamic links

#### CSS
- Use CSS custom properties (variables) for colors
- Follow mobile-first responsive design
- Organize styles by component
- Remove duplicate styles
- Use consistent color scheme

**Color Scheme**:
```css
--primary: #16A2AC      (Teal background)
--secondary: #128A94    (Dark teal for headers)
--accent: #FDC500       (Yellow/gold for buttons)
--light: #DFF6F8        (Light teal for containers)
--danger: #E63946       (Red for delete actions)
```

#### JavaScript
- Use `fetch` API for HTTP requests
- Use `const` and `let` (never `var`)
- Add comments for complex logic
- Handle errors with `.catch()`
- Use descriptive function names
- Organize code: event listeners → data fetching → DOM manipulation

### Database

1. **Naming**
   - Table names: snake_case, plural (e.g., `users`, `rooms`, `reservations`)
   - Column names: snake_case (e.g., `user_id`, `full_name`)
   - Foreign keys: `{table}_id` (e.g., `user_id`)

2. **Entity Relationships**
   - Users: Athletes (ATHLETE role) and Admins (ADMIN role)
   - Rooms: Can hold multiple reservations
   - Reservations: Join user + room + date/time

## API Endpoints

### Public Endpoints
- `GET /` - Home page
- `GET /about` - About page
- `GET /rooms` - Browse rooms
- `GET /trainers` - Browse trainers
- `GET /contact` - Contact page
- `GET /login` - Login form
- `POST /login` - Login submission (Spring Security)
- `GET /signup` - Signup form
- `POST /signup` - Signup submission
- `GET /logout` - Logout (redirects to home)

### Admin Endpoints
- `GET /admin/dashboard` - Admin dashboard
- `GET /admin/rooms` - Room management
- `POST /admin/rooms/add` - Add room
- `GET /admin/rooms/list` - List rooms (JSON)
- `GET /admin/athletes` - Athlete management
- `GET /admin/schedule/schedule` - Schedule editor

### REST API (Admin only)

**Users**
- `GET /users` - List all users
- `POST /users/add` - Add user
- `DELETE /users/delete/{username}` - Delete user
- `PATCH /users/updateRole/{username}` - Update user role
- `GET /users/search?query=...` - Search users
- `GET /users/getByFullName?fullName=...` - Get user by name

**Rooms**
- `GET /room/details?name=...` - Get room details
- `DELETE /room/delete/{id}` - Delete room

**Reservations**
- `POST /reservation/add?...` - Add reservation
- `GET /reservation/getByRoom?room=...&date=...` - Get reservations
- `DELETE /reservation/delete?reservationId=...` - Delete reservation

### Athlete Endpoints
- `GET /athlete/dashboard` - Athlete dashboard
- `POST /athlete/reserve` - Make room reservation

## Configuration

### Database (application.properties)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mygym
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

### Security
- CSRF: Disabled
- Login page: `/login`
- Logout URL: `/logout`
- Default redirect after login: Role-based (admin → /admin/dashboard, athlete → /athlete/dashboard)
- Password encoding: BCrypt

## Common Tasks

### Adding a New Feature

1. **Create Model** (`src/main/java/com/example/model/`)
   - Add JPA entity with annotations
   - Include getters/setters

2. **Create Repository** (`src/main/java/com/example/repository/`)
   - Extend `JpaRepository<Entity, ID>`
   - Add custom query methods if needed

3. **Create Service** (`src/main/java/com/example/service/`)
   - Handle business logic
   - Use repository methods

4. **Create Controller** (`src/main/java/com/example/controller/`)
   - Handle HTTP requests
   - Use service methods

5. **Create Template** (`src/main/resources/templates/`)
   - Use Thymeleaf for dynamic content
   - Include necessary scripts/stylesheets

6. **Add Styling** (`src/main/resources/static/css/`)
   - Use existing CSS variables
   - Follow project color scheme

### Debugging Tips

1. **Check Console Logs**
   - Spring Boot logs startup messages
   - Watch for SQL warnings

2. **Browser DevTools**
   - Check Network tab for failed requests
   - Check Console for JavaScript errors

3. **Add Logging**
   ```java
   System.out.println("Debug info: " + variable);
   ```

4. **Database Inspection**
   - Check MySQL directly for data issues
   - Use H2 console if enabled

## Testing

Currently, no automated tests are configured. Consider adding:
- JUnit 5 for unit tests
- Spring Test for integration tests
- Mock objects for isolating components

## Performance Considerations

1. **Database**
   - Add indexes for frequently queried columns
   - Use pagination for large result sets

2. **Frontend**
   - Minimize CSS/JS bundle sizes
   - Use lazy loading for images
   - Optimize Bootstrap CDN usage

## Security Best Practices

1. Never commit secrets or credentials
2. Always hash passwords (BCrypt)
3. Validate user input on both frontend and backend
4. Use proper HTTP methods (POST for mutations)
5. Implement CSRF protection if enabled
6. Regular security updates for dependencies

## Git Workflow

1. Create feature branch: `git checkout -b feature/feature-name`
2. Make changes with meaningful commits
3. Test changes locally
4. Push to remote: `git push origin feature/feature-name`
5. Create pull request for code review
6. Merge to main after approval

## Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Thymeleaf Documentation](https://www.thymeleaf.org/)
- [Bootstrap Documentation](https://getbootstrap.com/)
- [MySQL Documentation](https://dev.mysql.com/doc/)
