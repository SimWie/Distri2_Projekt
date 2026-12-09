package ch.hftm.blog.boundary;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import ch.hftm.blog.entity.Blog;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BlogResourceTest {

    private static Long createdBlogId;

    @Test
    @Order(1)
    public void testGetBlogsPublicEndpointReturnsOk() {
        given()
            .when().get("/blogs")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @Order(2)
    public void testGetBlogsWithSearchAndPaging() {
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
    @Order(3)
    public void testGetProtectedEndpointWithoutTokenReturns401() {
        given()
            .when().get("/blogs/1")
            .then()
                .statusCode(401);
    }

    @Test
    @Order(4)
    @TestSecurity(user = "alice", roles = {"admin"})
    public void testGetProtectedEndpointWithTokenReturns200() {
        given()
            .when().get("/blogs/1")
            .then()
                .statusCode(200)
                .body("id", is(1));
    }

    @Test
    @Order(5)
    public void testCreateBlogWithoutAuthReturns401() {
        Blog blog = new Blog("Unauthorized", "hacker", "Should fail");

        given()
            .contentType(ContentType.JSON)
            .body(blog)
            .when().post("/blogs")
            .then()
                .statusCode(401);
    }

    @Test
    @Order(6)
    @TestSecurity(user = "bob", roles = {"user"})
    public void testCreateBlogWithInsufficientRoleReturns403() {
        Blog blog = new Blog("Forbidden", "bob", "Should fail with 403");

        given()
            .contentType(ContentType.JSON)
            .body(blog)
            .when().post("/blogs")
            .then()
                .statusCode(403);
    }

    @Test
    @Order(7)
    @TestSecurity(user = "alice", roles = {"admin"})
    public void testCreateBlogWithAdminRoleReturns201() {
        Blog newBlog = new Blog("Testing Security", "alice", "Created with Quarkus TestSecurity");

        Number id = given()
            .contentType(ContentType.JSON)
            .body(newBlog)
            .when().post("/blogs")
            .then()
                .statusCode(201)
                .header("Location", not(emptyOrNullString()))
                .body("title", is("Testing Security"))
                .body("author", is("alice"))
                .body("valid", is(true))
                .extract().path("id");

        createdBlogId = id.longValue();
    }

    @Test
    @Order(8)
    @TestSecurity(user = "alice", roles = {"admin"})
    public void testUpdateBlogWithAdminRoleReturns200() {
        Blog updatedBlog = new Blog("Updated Security Title", "alice", "Updated content");

        given()
            .contentType(ContentType.JSON)
            .body(updatedBlog)
            .when().put("/blogs/" + createdBlogId)
            .then()
                .statusCode(200)
                .body("title", is("Updated Security Title"))
                .body("valid", is(true));
    }

    @Test
    @Order(9)
    @TestSecurity(user = "alice", roles = {"admin"})
    public void testDeleteBlogWithAdminRoleReturns204() {
        given()
            .when().delete("/blogs/" + createdBlogId)
            .then()
                .statusCode(204);

        // Verify blog is deleted
        given()
            .when().get("/blogs/" + createdBlogId)
            .then()
                .statusCode(404);
    }

    @Test
    @Order(10)
    @TestSecurity(user = "alice", roles = {"admin"})
    public void testDeleteNonExistingBlogReturns404() {
        given()
            .when().delete("/blogs/999999")
            .then()
                .statusCode(404);
    }
}
