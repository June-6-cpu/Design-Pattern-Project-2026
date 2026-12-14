package src.importers;

import src.assets.Asset;
import src.adapters.ImageAdapter;

public class ImageImporter extends AssetImporter {
    @Override
    protected Asset createAsset(String filePath) {
        return new ImageAdapter(filePath);
    }
}