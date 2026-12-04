package assets;

import java.io.File;

public abstract class BaseAsset implements Asset {

    protected String fileName;
    protected String filePath;

    public BaseAsset(String filePath) {
        this.filePath = filePath;
        this.fileName = new File(filePath).getName();
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    @Override
    public String getFilePath() {
        return filePath;
    }
}
