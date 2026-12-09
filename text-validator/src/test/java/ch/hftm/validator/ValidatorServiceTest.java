package ch.hftm.validator;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class ValidatorServiceTest {

    @Test
    public void testServiceInitialized() {
        ValidatorService service = new ValidatorService();
        assertNotNull(service);
        // Unit 04: Implement tests for Mutiny reactive validation pipeline
    }
}
