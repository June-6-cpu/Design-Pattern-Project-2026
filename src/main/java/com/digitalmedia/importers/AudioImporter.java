package com.digitalmedia.importers;

<<<<<<< HEAD
import src.assets.Asset;
import src.adapters.AudioAdapter;
=======
import assets.Asset;
import assets.AudioAsset;
>>>>>>> origin/main

public class AudioImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new AudioAdapter(filePath);
    }

}