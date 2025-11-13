public class MultimediaItem {

    // file name or text content
    private String content;
    // 1 = text, 2 = audio, 3 = image, 4 = html
    private int type;

    public MultimediaItem(String newContent, int newType) {
        content = newContent;
        type = newType;
    }

    public String getContent() {
        return content;
    }

    public int getType() {
        return type;
    }
}
