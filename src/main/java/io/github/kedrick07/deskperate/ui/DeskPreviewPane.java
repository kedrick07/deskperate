package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.resource.ResourceLoader;
import javafx.geometry.Insets;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.embed.swing.SwingFXUtils;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Objects;

/** Responsive layered desk preview with a preview-only PNG snapshot operation. */
public final class DeskPreviewPane extends StackPane {

    private static final int SNAPSHOT_WIDTH = 1920;
    private static final int SNAPSHOT_HEIGHT = 1080;

    private final StackPane canvas = new StackPane();
    private final ImageView deskView = createLayerView();
    private final StackPane overlayLayer = new StackPane();

    public DeskPreviewPane(ResourceLoader resources) {
        Objects.requireNonNull(resources, "resources must not be null");
        getStyleClass().add("preview-card");
        setPadding(new Insets(12));
        setMinWidth(320);
        setPrefWidth(780);

        canvas.getStyleClass().add("preview-canvas");
        canvas.setMinSize(320, 180);
        canvas.setPrefSize(780, 438.75);
        canvas.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        canvas.prefHeightProperty().bind(canvas.widthProperty().multiply(9.0 / 16.0));

        ImageView roomView = createLayerView();
        roomView.setImage(resources.previewRoomBackground());
        canvas.getChildren().addAll(roomView, deskView, overlayLayer);
        getChildren().add(canvas);
    }

    public void render(DeskConfiguration configuration, ResourceLoader resources) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        deskView.setImage(resources.deskImage(configuration.size(), configuration.material()));
        overlayLayer.getChildren().clear();
        for (Image overlay : resources.accessoryOverlays(configuration)) {
            ImageView overlayView = createLayerView();
            overlayView.setImage(overlay);
            overlayLayer.getChildren().add(overlayView);
        }
    }

    /** Captures only the layered product canvas at the source-art resolution. */
    public byte[] snapshotPng() throws IOException {
        canvas.applyCss();
        canvas.layout();
        if (canvas.getWidth() <= 0 || canvas.getHeight() <= 0) {
            throw new IllegalStateException("Preview canvas must be laid out before it can be captured");
        }
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(new Scale(
                SNAPSHOT_WIDTH / canvas.getWidth(),
                SNAPSHOT_HEIGHT / canvas.getHeight()
        ));
        WritableImage snapshot = canvas.snapshot(
                parameters,
                new WritableImage(SNAPSHOT_WIDTH, SNAPSHOT_HEIGHT)
        );
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!ImageIO.write(SwingFXUtils.fromFXImage(snapshot, null), "png", output)) {
            throw new IOException("No PNG writer is available for preview snapshots");
        }
        return output.toByteArray();
    }

    private ImageView createLayerView() {
        ImageView view = new ImageView();
        view.fitWidthProperty().bind(canvas.widthProperty());
        view.fitHeightProperty().bind(canvas.heightProperty());
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}
