package ch.hftm.blog.control;

import java.time.LocalDateTime;

import org.jboss.logging.Logger;

import ch.hftm.blog.entity.Blog;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class DataInitialization {

    @Inject
    BlogRepository blogRepository;

    @Inject
    Logger logger;

    @Transactional
    public void init(@Observes StartupEvent event) {
        if (blogRepository.count() < 1) {
            logger.info("Initializing sample blog posts...");

            var blog1 = new Blog(
                "Willkommen bei Distributed Systems 2",
                "Simeon",
                "In diesem Kurs vertiefen wir Cloud-Deployment, reaktive Architekturen und Messaging mit Kafka."
            );
            blog1.setValid(true);
            blog1.setValidationDate(LocalDateTime.now());

            var blog2 = new Blog(
                "Event-Driven Architecture mit Quarkus",
                "Alice",
                "Mit SmallRye Reactive Messaging und Kafka lassen sich verteilte Systeme lose koppeln."
            );
            blog2.setValid(true);
            blog2.setValidationDate(LocalDateTime.now());

            blogRepository.persist(blog1);
            blogRepository.persist(blog2);
            logger.info("Sample blog posts initialized.");
        }
    }
}
