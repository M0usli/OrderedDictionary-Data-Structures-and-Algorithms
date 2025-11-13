import java.util.ArrayList;

public class Data {

    // key stored in this node
    private String name;
    // all multimedia items associated with this key
    private ArrayList<MultimediaItem> media;

    public Data(String newName) {
        name = newName;
        media = new ArrayList<MultimediaItem>();
    }

    // add a new multimedia item to this key
    public void add(MultimediaItem newItem) {
        media.add(newItem);
    }

    public String getName() {
        return name;
    }

    public ArrayList<MultimediaItem> getMedia() {
        return media;
    }
}
