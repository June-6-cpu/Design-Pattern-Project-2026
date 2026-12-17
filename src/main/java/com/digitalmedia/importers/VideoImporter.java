package com.digitalmedia.importers;

import assets.Asset;
import assets.VideoAsset;

public class VideoImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new VideoAsset(filePath);
    }

}
