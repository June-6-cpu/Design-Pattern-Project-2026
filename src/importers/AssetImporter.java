package src.importers;

import src.assets.Asset;

public abstract class AssetImporter {

    public abstract Asset importAsset(String filePath);

}
