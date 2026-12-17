package com.digitalmedia.importers;

import com.digitalmedia.assets.Asset;

public abstract class AssetImporter {

    // the factory method: subclasses decide which asset to create
    protected abstract Asset createAsset(String filePath);

    // shared workflow: same for every importer
    public final Asset importAsset(String filePath) {
        Asset asset = createAsset(filePath);

        if (!asset.validate()) {
            throw new IllegalArgumentException(
                    "Invalid " + asset.getFileType() + " file: " + filePath);
        }

        return asset;
    }
}