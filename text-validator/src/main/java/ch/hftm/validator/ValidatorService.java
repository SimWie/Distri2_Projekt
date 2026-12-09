package ch.hftm.validator;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Starter template for the reactive text validation service.
 * The Mutiny reactive stream pipeline and Kafka messaging
 * will be implemented in Unit 04 and Unit 06.
 */
@ApplicationScoped
public class ValidatorService {

    public record ValidationRequest(long id, String text) {}
    public record ValidationResponse(long id, boolean valid) {}

    // TODO Unit 04: Implement reactive validation pipeline with SmallRye Mutiny
    // TODO Unit 06: Connect @Incoming and @Outgoing Kafka channels
}
