package src.importers;

import src.assets.Asset;
import src.assets.VideoAsset;

public class VideoImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new VideoAsset(filePath);
    }

}
