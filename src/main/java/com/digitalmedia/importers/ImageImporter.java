package com.digitalmedia.importers;

<<<<<<< HEAD
import src.assets.Asset;
import src.adapters.ImageAdapter;
=======
import assets.Asset;
import assets.ImageAsset;
>>>>>>> origin/main

public class ImageImporter extends AssetImporter {
    @Override
    protected Asset createAsset(String filePath) {
        return new ImageAdapter(filePath);
    }
}