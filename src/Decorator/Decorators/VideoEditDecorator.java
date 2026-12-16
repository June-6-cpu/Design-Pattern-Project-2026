package Decorator.Decorators;
import Decorator.MediaComponent;
import Decorator.MediaDecorator;
import Decorator.OperationInterfaces.VideoOperation;
import Decorator.MediaOperation;

public class VideoEditDecorator extends MediaDecorator {

    private final String description;

    public VideoEditDecorator(
            MediaComponent media,
            String description) {

        super(media);

        if (!media.getMediaType().equals("VIDEO")) {
            throw new IllegalArgumentException(
                    "Video edit requires video media."
            );
        }

        this.description = description;
    }

    @Override
    protected MediaOperation getOperationsDescription() {

        return new VideoOperation() {

            @Override
            public String getDescription() {
                return description;
            }
        };
    }
}

