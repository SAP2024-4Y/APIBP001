package com.university.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String DESCRIPTION = """
            ## University Management API — Usage Guide

            ### Authentication
            All endpoints (except `POST /auth/token`) require a **Bearer JWT token**.

            **Step 1 — Obtain a token:**
            ```
            POST /api/v1/auth/token
            {
              "username": "demo",
              "password": "demo-password"
            }
            ```

            **Step 2 — Authorize in Swagger UI:**
            Click the **Authorize** button (top-right 🔒), paste the token value (without `Bearer `), and click *Authorize*.

            **Step 3 — Make requests:**
            All subsequent requests will automatically include the `Authorization: Bearer <token>` header.

            ---

            ### Rate Limiting
            The API enforces **100 requests per minute per IP**.\\
            Exceeding the limit returns `429 Too Many Requests`.

            ---

            ### Pagination
            List endpoints use **cursor-based pagination**:

            | Parameter | Description | Default |
            |-----------|-------------|---------|
            | `after`   | Cursor from the previous response | — |
            | `limit`   | Page size (max 100) | 20 |

            The response includes a `nextCursor` field. Pass it as `after` to fetch the next page.

            ---

            ### Error Responses
            All errors follow a consistent envelope:
            ```json
            {
              "status": 404,
              "error": "Not Found",
              "message": "Student with id 999 not found",
              "path": "/api/v1/students/999",
              "timestamp": "2024-01-01T12:00:00Z"
            }
            ```

            | Status | Meaning |
            |--------|---------|
            | 400 | Validation error |
            | 401 | Missing or invalid JWT |
            | 404 | Resource not found |
            | 409 | Conflict (e.g. duplicate schedule) |
            | 429 | Rate limit exceeded |
            | 500 | Internal server error |

            ---

            ### Available Resources
            | Resource | Base Path | Description |
            |----------|-----------|-------------|
            | Authentication | `/api/v1/auth` | Obtain a JWT token using demo credentials |
            | Students | `/api/v1/students` | Enrolment records — personal details, major, status; cursor-paginated |
            | Courses | `/api/v1/courses` | Course catalogue — credits, pricing, instructor assignment; cursor-paginated |
            | Faculty | `/api/v1/faculty` | Instructors who can be assigned to courses — department and academic title |
            | Schedules | `/api/v1/schedules` | Book courses into rooms with automatic room and instructor conflict detection |
            | Campus Locations | `/api/v1/locations` | Classrooms, labs, and auditoriums with GPS coordinates and proximity search |

            ---

            ### GraphQL
            A GraphQL endpoint is also available at `/graphql`.\\
            Use the interactive GraphiQL explorer at [/graphiql](/graphiql).
            """;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("University Management API")
                        .version("1.0.0")
                        .description(DESCRIPTION)
                        .contact(new Contact()
                                .name("University API Team")))
                .externalDocs(new ExternalDocumentation()
                        .description("OpenAPI Spec (YAML)")
                        .url("/api/v1/openapi"))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
