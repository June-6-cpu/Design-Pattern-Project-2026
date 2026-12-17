package com.digitalmedia.Decorator.OperationInterfaces;

import java.awt.image.BufferedImage;

import Decorator.MediaOperation;

public interface ImageOperation extends MediaOperation {
    BufferedImage apply(BufferedImage image);
}


