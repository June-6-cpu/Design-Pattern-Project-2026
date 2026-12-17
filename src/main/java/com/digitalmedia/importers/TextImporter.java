package com.digitalmedia.importers;

import assets.Asset;
import assets.TextAsset;

public class TextImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new TextAsset(filePath);
    }
}
