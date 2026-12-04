package src.importers;

import src.assets.Asset;
import src.assets.VideoAsset;

public class VideoImporter extends AssetImporter {

    @Override
    public Asset importAsset(String filePath) {
        return new VideoAsset(filePath);
    }

}
