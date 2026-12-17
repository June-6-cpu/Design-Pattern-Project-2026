package com.digitalmedia.importers;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.adapters.ImageAdapter;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.ImageAsset;


public class ImageImporter extends AssetImporter {
    @Override
    protected Asset createAsset(String filePath) {
        return new ImageAdapter(filePath);
    }
}