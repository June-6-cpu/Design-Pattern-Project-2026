package com.digitalmedia.importers;

import assets.Asset;
import assets.AudioAsset;

public class AudioImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new AudioAsset(filePath);
    }

}
