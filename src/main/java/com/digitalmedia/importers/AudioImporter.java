package com.digitalmedia.importers;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.adapters.AudioAdapter;

import com.digitalmedia.assets.Asset;
import com.digitalmedia.assets.AudioAsset;


public class AudioImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new AudioAdapter(filePath);
    }

}