package com.digitalmedia.importers;

import assets.Asset;
import assets.ImageAsset;

public class ImageImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new ImageAsset(filePath);
    }

}
