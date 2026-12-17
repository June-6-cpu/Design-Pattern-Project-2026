package com.digitalmedia.Decorator.OperationInterfaces;


import javax.sound.sampled.AudioInputStream;

import com.digitalmedia.Decorator.MediaOperation;

public interface AudioOperation extends MediaOperation {
    AudioInputStream apply(AudioInputStream audio) throws Exception;
}

