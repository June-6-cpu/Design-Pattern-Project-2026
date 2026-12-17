package com.digitalmedia.Decorator;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;

public abstract class MediaDecorator implements MediaComponent{

    protected final MediaComponent mediaComponent;

    public MediaDecorator(MediaComponent mediaComponent){
        this.mediaComponent=mediaComponent;
    }

    @Override
    public Path getOriginalPath(){
        return mediaComponent.getOriginalPath();
    }

    @Override
    public String getMediaType(){
        return mediaComponent.getMediaType();
    }

    @Override
    public List<MediaOperation> getOperations(){
        List<MediaOperation> operations = new ArrayList<>(mediaComponent.getOperations());
        operations.add(getOperationsDescription());
        return List.copyOf(operations);
    }

    protected abstract MediaOperation getOperationsDescription();

    

    
}
