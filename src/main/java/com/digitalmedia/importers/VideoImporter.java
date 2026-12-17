package com.digitalmedia.importers;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.adapters.VideoAdapter;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.VideoAsset;


public class VideoImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new VideoAdapter(filePath);
    }

}
