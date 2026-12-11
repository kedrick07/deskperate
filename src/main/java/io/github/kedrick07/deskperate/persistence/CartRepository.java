package io.github.kedrick07.deskperate.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.github.kedrick07.deskperate.model.CartItem;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

/** Stores cart metadata and preview PNGs in the user's Deskperate data folder. */
public final class CartRepository {

    private static final int FORMAT_VERSION = 1;
    private final Path dataDirectory;
    private final Path cartFile;
    private final Path snapshotsDirectory;
    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public CartRepository() {
        this(Path.of(System.getProperty("user.home"), ".deskperate"));
    }

    /** Creates a repository rooted at the supplied data directory. */
    public CartRepository(Path dataDirectory) {
        this.dataDirectory = dataDirectory.toAbsolutePath().normalize();
        this.cartFile = this.dataDirectory.resolve("cart.json");
        this.snapshotsDirectory = this.dataDirectory.resolve("snapshots");
    }

    /** Loads the versioned cart or returns an empty list when no cart exists. */
    public List<CartItem> load() throws IOException {
        if (!Files.exists(cartFile)) {
            return List.of();
        }
        CartDocument document = objectMapper.readValue(cartFile.toFile(), CartDocument.class);
        if (document == null || document.items() == null) {
            throw new IOException("Cart data is incomplete: " + cartFile);
        }
        if (document.version() != FORMAT_VERSION) {
            throw new IOException("Unsupported cart data version: " + document.version());
        }
        if (document.items().stream().anyMatch(Objects::isNull)) {
            throw new IOException("Cart data contains an empty item: " + cartFile);
        }
        return List.copyOf(document.items());
    }

    /** Atomically replaces persisted cart metadata. */
    public void save(List<CartItem> items) throws IOException {
        Files.createDirectories(dataDirectory);
        Path tempFile = Files.createTempFile(dataDirectory, "cart-", ".tmp");
        try {
            objectMapper.writeValue(tempFile.toFile(), new CartDocument(FORMAT_VERSION, List.copyOf(items)));
            try {
                Files.move(tempFile, cartFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(tempFile, cartFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    /** Writes a generated preview image to the cart snapshot directory. */
    public void saveSnapshot(String fileName, byte[] pngBytes) throws IOException {
        validateSnapshotName(fileName);
        if (pngBytes == null || pngBytes.length == 0) {
            throw new IllegalArgumentException("Snapshot PNG must contain data");
        }
        Files.createDirectories(snapshotsDirectory);
        Path target = snapshotPath(fileName);
        Path tempFile = Files.createTempFile(snapshotsDirectory, "snapshot-", ".tmp");
        try {
            Files.write(tempFile, pngBytes);
            try {
                Files.move(tempFile, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(tempFile, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    /** Returns the path for a validated generated snapshot filename. */
    public Path snapshotPath(String fileName) {
        validateSnapshotName(fileName);
        return snapshotsDirectory.resolve(fileName);
    }

    /** Deletes a generated preview snapshot if it still exists. */
    public void deleteSnapshot(String fileName) throws IOException {
        validateSnapshotName(fileName);
        Files.deleteIfExists(snapshotPath(fileName));
    }

    private static void validateSnapshotName(String fileName) {
        if (fileName == null || !fileName.matches("[0-9a-fA-F-]+\\.png")) {
            throw new IllegalArgumentException("Snapshot file name must be a generated PNG name");
        }
    }

    private record CartDocument(int version, List<CartItem> items) {
    }
}
