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
            Student and Course list endpoints use **cursor-based pagination**:

            | Parameter | Description | Default |
            |-----------|-------------|---------|
            | `after`   | Opaque cursor from the previous response's `nextCursor` field | — (first page) |
            | `limit`   | Records per page (max 100) | 20 |

            Response shape:
            ```json
            {
              "data": [ ... ],
              "count": 20,
              "hasMore": true,
              "nextCursor": "aWQ6MjA6ZXhwOjE3..."
            }
            ```

            Pass `nextCursor` as `after` on the next request. When `hasMore` is `false`, you have reached the last page.

            **Cursor expiry:** Cursors are valid for **24 hours**. An expired or malformed cursor returns `400 Bad Request`.

            ---

            ### Filtering
            In addition to paginated list endpoints, each major resource exposes a `/filter` endpoint that returns all matching records without pagination:

            | Endpoint | Supported filters |
            |----------|-------------------|
            | `GET /api/v1/students/filter` | `status` (ACTIVE / INACTIVE), `major` |
            | `GET /api/v1/courses/filter` | `status` (ACTIVE / INACTIVE), `category`, `instructorId` |
            | `GET /api/v1/faculty/filter` | `status` (ACTIVE / INACTIVE), `department` |

            All filter parameters are optional and can be combined. Omitting all parameters returns every record.

            ---

            ### Status Enums
            Entity statuses are strongly typed. Valid values per resource:

            | Resource | Enum | Values |
            |----------|------|--------|
            | Student | `StudentStatus` | `ACTIVE`, `INACTIVE` |
            | Course | `CourseStatus` | `ACTIVE`, `INACTIVE` |
            | Faculty | `FacultyStatus` | `ACTIVE`, `INACTIVE` |
            | Campus Location | `LocationType` | `CLASSROOM`, `LAB`, `AUDITORIUM` |
            | Course Schedule | `ScheduleStatus` | `SCHEDULED`, `CANCELLED`, `COMPLETED` |
            | Enrollment | `EnrollmentStatus` | `ENROLLED`, `DROPPED`, `COMPLETED` |
            | Grade | `LetterGrade` | `A_PLUS`, `A`, `A_MINUS`, `B_PLUS`, `B`, `B_MINUS`, `C_PLUS`, `C`, `C_MINUS`, `D`, `F` |

            ---

            ### Audit Fields
            All entities expose `createdAt` and `updatedAt` timestamps (ISO-8601, read-only). These are set automatically on creation and update — you do not need to include them in request bodies.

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
            | 400 | Validation error, duplicate enrollment, or expired/invalid pagination cursor |
            | 401 | Missing or invalid JWT |
            | 404 | Resource not found |
            | 409 | Conflict (e.g. room or instructor already booked in the requested time window) |
            | 429 | Rate limit exceeded (100 req/min per IP) |
            | 500 | Internal server error |

            ---

            ### Available Resources
            | Resource | Base Path | Description |
            |----------|-----------|-------------|
            | Authentication | `/api/v1/auth` | JWT token issued against demo credentials |
            | Students | `/api/v1/students` | Student records with personal details, major, enrollment year, and status |
            | Courses | `/api/v1/courses` | Course catalogue with credits, pricing, category, and instructor assignment |
            | Faculty | `/api/v1/faculty` | Instructor profiles with department, academic title, and status |
            | Campus Locations | `/api/v1/locations` | Physical rooms and labs with GPS coordinates and proximity search |
            | Schedules | `/api/v1/schedules` | Time-slot bookings linking a course, a room, and a time window |
            | Enrollments | `/api/v1/enrollments` | Student–course links with status (ENROLLED, DROPPED, COMPLETED) |
            | Grades | `/api/v1/enrollments/{id}/grade` | Letter grade and GPA points for a completed enrollment |
            | Transcript | `/api/v1/students/{id}/transcript` | Full academic record with all grades, cumulative GPA, and total credits |

            ---

            ### GraphQL
            A GraphQL endpoint is also available at `/graphql` and mirrors the REST API including\\
            enrollments, grades, and transcripts.\\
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
