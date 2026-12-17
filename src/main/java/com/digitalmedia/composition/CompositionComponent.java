package com.digitalmedia.composition;
import java.util.List;
import java.util.Collections;

public interface CompositionComponent {

    String getName();

    void display(String indent);

    // Default behavior for leaf objects:
    default void addChild(CompositionComponent component) {
        throw new UnsupportedOperationException(
            "This component cannot contain children."
        );
    }

    default void removeChild(CompositionComponent component) {
        throw new UnsupportedOperationException(
            "This component cannot contain children."
        );
    }

    default List<CompositionComponent> getChildren() {
        return Collections.emptyList();
    }
}
