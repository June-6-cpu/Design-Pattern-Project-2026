package src.importers;

import src.assets.Asset;
import src.assets.TextAsset;

public class TextImporter extends AssetImporter {

    @Override
    protected Asset createAsset(String filePath) {
        return new TextAsset(filePath);
    }
}
