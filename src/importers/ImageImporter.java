package src.importers;

import src.assets.Asset;
import src.assets.ImageAsset;

public class ImageImporter extends AssetImporter {

    @Override
    public Asset importAsset(String filePath) {
        return new ImageAsset(filePath);
    }

}
