package src.importers;

import src.assets.Asset;
import src.adapters.VideoAdapter;

public class VideoImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new VideoAdapter(filePath);
    }

}
