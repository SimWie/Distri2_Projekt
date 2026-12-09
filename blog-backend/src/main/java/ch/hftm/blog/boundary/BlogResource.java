package ch.hftm.blog.boundary;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.hftm.blog.control.BlogRepository;
import ch.hftm.blog.entity.Blog;
import io.quarkus.security.Authenticated;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

@RunOnVirtualThread
@Path("/blogs")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Blogs", description = "Blog management operations")
public class BlogResource {

    @Inject
    BlogRepository blogRepository;

    @GET
    @Operation(summary = "Get all blogs", description = "Returns blog posts with optional search and pagination")
    public List<Blog> getBlogs(
            @QueryParam("searchString") Optional<String> searchString,
            @QueryParam("page") Optional<Integer> page,
            @QueryParam("size") Optional<Integer> size) {
        return blogRepository.findBlogs(searchString, page, size);
    }

    @GET
    @Path("/{id}")
    @Authenticated
    @Operation(summary = "Get a blog by ID", description = "Returns a single blog post for authenticated users")
    public Response getBlog(@PathParam("id") Long id) {
        return blogRepository.findByIdOptional(id)
                .map(blog -> Response.ok(blog).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @POST
    @RolesAllowed("admin")
    @Operation(summary = "Create a blog post", description = "Persists a new blog post")
    public Response createBlog(Blog blog, @Context UriInfo uriInfo) {
        blogRepository.persistNewBlog(blog);

        URI location = uriInfo.getAbsolutePathBuilder().path(Long.toString(blog.getId())).build();
        return Response.created(location).entity(blog).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("admin")
    @Transactional
    @Operation(summary = "Update a blog post", description = "Updates title and content")
    public Response updateBlog(@PathParam("id") Long id, Blog updatedBlog) {
        Blog existingBlog = blogRepository.findById(id);
        if (existingBlog == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        existingBlog.setTitle(updatedBlog.getTitle());
        existingBlog.setContent(updatedBlog.getContent());
        if (updatedBlog.getAuthor() != null) {
            existingBlog.setAuthor(updatedBlog.getAuthor());
        }
        existingBlog.setValid(true);
        existingBlog.setValidationDate(LocalDateTime.now());

        return Response.ok(existingBlog).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("admin")
    @Transactional
    @Operation(summary = "Delete a blog post", description = "Deletes a blog post by ID")
    public Response deleteBlog(@PathParam("id") Long id) {
        boolean deleted = blogRepository.deleteBlog(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
