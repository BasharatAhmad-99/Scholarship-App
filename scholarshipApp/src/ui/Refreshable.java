package ui;

/** Every tab implements this so it can reload its data when the user opens it. */
public interface Refreshable {
    void refresh();
}
