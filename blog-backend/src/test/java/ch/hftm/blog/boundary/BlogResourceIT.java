package ch.hftm.blog.boundary;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;

import org.junit.jupiter.api.Test;

import ch.hftm.blog.entity.Blog;
import io.quarkus.test.junit.QuarkusIntegrationTest;
import io.restassured.http.ContentType;

/**
 * Integration Test executing against the packaged runner / container (Black-Box).
 * Verifies that the deployed application starts up, connects to MySQL/Kafka,
 * exposes health probes, and correctly enforces authentication.
 */
@QuarkusIntegrationTest
public class BlogResourceIT {

    @Test
    public void testPublicBlogsEndpoint() {
        given()
            .when().get("/blogs")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    public void testPublicBlogsSearchAndPaging() {
        given()
            .queryParam("searchString", "Distributed")
            .queryParam("page", 0)
            .queryParam("size", 5)
            .when().get("/blogs")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    public void testHealthCheckLivenessAndReadiness() {
        given()
            .when().get("/q/health")
            .then()
                .statusCode(200)
                .body("status", is("UP"));
    }

    @Test
    public void testProtectedEndpointWithoutAuthReturns401() {
        given()
            .when().get("/blogs/1")
            .then()
                .statusCode(401);
    }

    @Test
    public void testCreateBlogWithoutAuthReturns401() {
        Blog blog = new Blog("Unauthorized", "hacker", "Should fail");

        given()
            .contentType(ContentType.JSON)
            .body(blog)
            .when().post("/blogs")
            .then()
                .statusCode(401);
    }
}
