package com.digitalmedia.importers;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.TextAsset;

public class TextImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new TextAsset(filePath);
    }
}
