package com.digitalmedia.Decorator;
import java.nio.file.Path;
import java.util.List;
 public class OriginalMedia implements MediaComponent{

    private final Path originalPath;
    private final String mediaType;

    public OriginalMedia (Path path , String type){
      this.originalPath=path;
      this.mediaType=type;
    }
    public Path getOriginalPath(){
        return originalPath;
    }

    public String getMediaType(){
        return mediaType;
    }
    public List<MediaOperation> getOperations(){
        return List.of();
    }


 }
