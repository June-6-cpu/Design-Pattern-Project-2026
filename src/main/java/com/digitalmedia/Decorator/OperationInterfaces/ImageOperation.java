package com.digitalmedia.Decorator.OperationInterfaces;

import java.awt.image.BufferedImage;

import com.digitalmedia.Decorator.MediaOperation;

public interface ImageOperation extends MediaOperation {
    BufferedImage apply(BufferedImage image);
}


