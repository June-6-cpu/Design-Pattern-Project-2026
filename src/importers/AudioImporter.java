package src.importers;

import src.assets.Asset;
import src.assets.AudioAsset;

public class AudioImporter extends AssetImporter {

    @Override
    public Asset importAsset(String filePath) {
        return new AudioAsset(filePath);
    }

}
