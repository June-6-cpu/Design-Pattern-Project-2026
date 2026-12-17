package com.digitalmedia.composition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class CompositionContainer
        implements CompositionComponent {

    protected String name;

    private List<CompositionComponent> children =
            new ArrayList<>();

    public CompositionContainer(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    // Each subclass decides which children it accepts.
    protected abstract boolean canAccept(
            CompositionComponent component);

    @Override
    public void addChild(CompositionComponent component) {

        if (component == null) {
            throw new IllegalArgumentException(
                    "Component cannot be null."
            );
        }

        if (!canAccept(component)) {
            throw new IllegalArgumentException(
                    "Invalid component type for " + name
            );
        }

        if (component == this || contains(component, this)) {
            throw new IllegalArgumentException(
                    "Cannot create a circular composition."
            );
        }

        children.add(component);
    }

    @Override
    public void removeChild(CompositionComponent component) {
        children.remove(component);
    }

    @Override
    public List<CompositionComponent> getChildren() {
        return Collections.unmodifiableList(children);
    }

    private boolean contains(
            CompositionComponent parent,
            CompositionComponent target) {

        if (parent == target) {
            return true;
        }

        for (CompositionComponent child : parent.getChildren()) {
            if (contains(child, target)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void display(String indent) {

        System.out.println(indent + getName());

        for (CompositionComponent child : children) {
            child.display(indent + "    ");
        }
    }

    public void moveChild(int fromIndex, int toIndex) {

        if (fromIndex < 0 || fromIndex >= children.size()
                || toIndex < 0 || toIndex >= children.size()) {
    
            throw new IndexOutOfBoundsException(
                "Invalid child position."
            );
        }
    
        CompositionComponent component = children.remove(fromIndex);
    
        children.add(toIndex, component);
    }
}

