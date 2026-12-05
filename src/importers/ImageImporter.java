package src.importers;

import src.assets.Asset;
import src.assets.ImageAsset;

public class ImageImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new ImageAsset(filePath);
    }

}
