package io.github.kedrick07.deskperate.resource;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceLoaderTest {

    @Test
    void reportsMissingClasspathImageClearly() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> new ResourceLoader().load("/images/not-a-real-image.png")
        );
        assertTrue(exception.getMessage().contains("/images/not-a-real-image.png"));
    }

    @Test
    void everyCataloguedImageResourceExistsOnTheClasspath() {
        ResourceLoader loader = new ResourceLoader();

        loader.catalogPaths().forEach(path ->
                assertNotNull(ResourceLoader.class.getResource(path), "Missing resource: " + path));
    }
}
