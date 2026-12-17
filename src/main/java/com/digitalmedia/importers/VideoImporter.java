package com.digitalmedia.importers;

<<<<<<< HEAD
import src.assets.Asset;
import src.adapters.VideoAdapter;
=======
import assets.Asset;
import assets.VideoAsset;
>>>>>>> origin/main

public class VideoImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new VideoAdapter(filePath);
    }

}
