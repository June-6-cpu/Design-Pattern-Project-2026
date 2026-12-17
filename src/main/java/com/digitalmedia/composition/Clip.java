package com.digitalmedia.composition;
import com.digitalmedia.assets.Asset;

public class Clip implements CompositionComponent {

    private String name;
    private Asset asset;

    private double startTime;
    private double endTime;

    public Clip(String name, Asset asset,
                double startTime, double endTime) {

        if (asset == null) {
            throw new IllegalArgumentException(
                "Asset cannot be null."
            );
        }

        if (startTime < 0 || endTime <= startTime) {
            throw new IllegalArgumentException(
                "Invalid clip time range."
            );
        }

        this.name = name;
        this.asset = asset;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Override
    public String getName() {
        return name;
    }

    public Asset getAsset() {
        return asset;
    }

    public double getStartTime() {
        return startTime;
    }

    public double getEndTime() {
        return endTime;
    }

    public double getDuration() {
        return endTime - startTime;
    }

    public void moveTo(double newStartTime) {

        if (newStartTime < 0) {
            throw new IllegalArgumentException(
                "Start time cannot be negative."
            );
        }

        double duration = getDuration();

        startTime = newStartTime;
        endTime = newStartTime + duration;
    }

    public void trimStart(double newStartTime) {

        if (newStartTime < startTime || newStartTime >= endTime) {
            throw new IllegalArgumentException(
                "Invalid new start time."
            );
        }

        startTime = newStartTime;
    }

    public void trimEnd(double newEndTime) {

        if (newEndTime <= startTime || newEndTime > endTime) {
            throw new IllegalArgumentException(
                "Invalid new end time."
            );
        }

        endTime = newEndTime;
    }

    @Override
    public void display(String indent) {

        System.out.println(
            indent + "Clip: " + name
            + " | Asset: " + asset.getFileName()
            + " | Type: " + asset.getFileType()
            + " | Start: " + startTime
            + " | End: " + endTime
            + " | Duration: " + getDuration()
        );
    }
}