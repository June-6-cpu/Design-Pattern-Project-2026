package com.digitalmedia.review;

public class PublishedState extends ReviewState {

    @Override public String name() { return "PUBLISHED"; }
        @Override public boolean canExport() { return true; }
}