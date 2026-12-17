package com.digitalmedia.composition;

public class CompositionManager {

    private Scene rootScene;

    public CompositionManager(String projectName) {
        rootScene = new Scene(projectName);
    }

    public Scene getRootScene() {
        return rootScene;
    }

    public void addScene(Scene scene) {
        rootScene.addChild(scene);
    }

    public void displayComposition() {
        System.out.println("=== Project Composition ===");
        rootScene.display("");
    }
}