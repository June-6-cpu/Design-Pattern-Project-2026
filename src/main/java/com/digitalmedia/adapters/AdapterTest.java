package com.digitalmedia.adapters;

public class AdapterTest {

    public static void main(String[] args) {

        ImageAdapter image = new ImageAdapter("testFiles/photo.png");

        AudioAdapter audio = new AudioAdapter("testFiles/song.wav");

        VideoAdapter video = new VideoAdapter("testFiles/movie.mp4");

        System.out.println("IMAGE");
        System.out.println(image.getFileName());
        System.out.println(image.validate());
        System.out.println(image.extractMetadata());

        System.out.println("\nAUDIO");
        System.out.println(audio.getFileName());
        System.out.println(audio.validate());
        System.out.println(audio.extractMetadata());

        System.out.println("\nVIDEO");
        System.out.println(video.getFileName());
        System.out.println(video.validate());
        System.out.println(video.extractMetadata());
    }
}