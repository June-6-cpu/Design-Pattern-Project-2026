package com.digitalmedia.composition;



public class Layer extends CompositionContainer {

    private boolean enabled;

    public Layer(String name) {
        super(name);
        this.enabled = true;
    }

    @Override
    protected boolean canAccept(CompositionComponent component) {
        return component instanceof Clip;
    }

    public void enable() {
        enabled = true;
    }

    public void disable() {
        enabled = false;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void display(String indent) {

        String status = enabled ? "Enabled" : "Disabled";

        System.out.println(
            indent + getName() + " [" + status + "]"
        );

        for (CompositionComponent child : getChildren()) {
            child.display(indent + "    ");
        }
    }
}