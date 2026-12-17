package com.digitalmedia.Decorator;
import java.nio.file.Path;
import java.util.List;

public interface MediaComponent{

    Path getOriginalPath();

    String getMediaType();

    List<MediaOperation> getOperations();
}