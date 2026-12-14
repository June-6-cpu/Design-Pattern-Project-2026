package src.importers;

import src.assets.Asset;
import src.adapters.AudioAdapter;

public class AudioImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new AudioAdapter(filePath);
    }

}