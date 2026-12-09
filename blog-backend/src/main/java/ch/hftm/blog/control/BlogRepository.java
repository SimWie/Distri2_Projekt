package ch.hftm.blog.control;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ch.hftm.blog.entity.Blog;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class BlogRepository implements PanacheRepository<Blog> {

    public List<Blog> findBlogs(Optional<String> searchString, Optional<Integer> page, Optional<Integer> size) {
        PanacheQuery<Blog> query;
        if (searchString.isPresent() && !searchString.get().isBlank()) {
            String pattern = "%" + searchString.get().toLowerCase() + "%";
            query = find("lower(title) like ?1 or lower(content) like ?1", Sort.descending("id"), pattern);
        } else {
            query = findAll(Sort.descending("id"));
        }
        if (page.isPresent() && size.isPresent()) {
            query = query.page(Page.of(page.get(), size.get()));
        }
        return query.list();
    }

    @Transactional
    public void persistNewBlog(Blog blog) {
        blog.setId(null);
        blog.setValid(true);
        blog.setValidationDate(LocalDateTime.now());
        persist(blog);
    }

    @Transactional
    public boolean deleteBlog(Long id) {
        return deleteById(id);
    }
}
