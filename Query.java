import java.io.*;
import java.util.ArrayList;
import java.util.StringTokenizer;

public class Query {

    private static BSTOrderedDictionary dictionary;

    // build the dictionary from the input file
    public Query(String inputFile) {
        dictionary = new BSTOrderedDictionary();

        try {
            BufferedReader br = new BufferedReader(new FileReader(inputFile));

            while (true) {
                String key = br.readLine();
                if (key == null) {
                    break;
                }
                String content = br.readLine();
                if (content == null) {
                    break;
                }

                int type = determineType(content);
                dictionary.put(dictionary.getRoot(), key, content, type);
            }

            br.close();
        } catch (IOException e) {
            System.out.println("Error reading input file.");
            System.exit(1);
        }
    }

    // detect the media type from the extension
    private int determineType(String s) {
        String lower = s.toLowerCase();
        if (lower.endsWith(".wav") || lower.endsWith(".mid")) {
            return 2;
        } else if (lower.endsWith(".jpg") || lower.endsWith(".gif")) {
            return 3;
        } else if (lower.endsWith(".html")) {
            return 4;
        } else {
            return 1;
        }
    }

    public static void main(String[] args) {
        String result;
        String nextCommand;
        StringReader keyboard = new StringReader();

        if (args.length != 1) {
            System.out.println("Usage: java Query fileName");
            System.exit(0);
        }

        new Query(args[0]);

        // simple command loop
        while (true) {
            nextCommand = keyboard.read("Enter next command: ");
            result = processCommand(nextCommand);
            System.out.println(result);
        }
    }

    public static String processCommand(String command) {
        StringTokenizer st = new StringTokenizer(command);
        if (!st.hasMoreTokens()) {
            return "Invalid command";
        }

        String cmd = st.nextToken().toLowerCase();

        try {
            if (cmd.equals("get")) {
                return doGet(st);
            } else if (cmd.equals("remove")) {
                return doRemove(st);
            } else if (cmd.equals("delete")) {
                return doDelete(st);
            } else if (cmd.equals("add")) {
                return doAdd(st);
            } else if (cmd.equals("next")) {
                return doNext(st);
            } else if (cmd.equals("prev")) {
                return doPrev(st);
            } else if (cmd.equals("first")) {
                return doFirst();
            } else if (cmd.equals("last")) {
                return doLast();
            } else if (cmd.equals("size")) {
                return doSize();
            } else if (cmd.equals("end")) {
                System.exit(0);
                return "";
            } else {
                return "Invalid command";
            }
        } catch (NumberFormatException e) {
            return "Invalid command";
        }
    }

    // ----------- individual commands -----------

    private static String doGet(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";

        String key = st.nextToken().toLowerCase();
        ArrayList<MultimediaItem> list =
                dictionary.get(dictionary.getRoot(), key);

        if (list == null || list.isEmpty()) {
            Data pred = dictionary.predecessor(dictionary.getRoot(), key);
            Data succ = dictionary.successor(dictionary.getRoot(), key);

            StringBuilder sb = new StringBuilder();
            sb.append("The word ").append(key)
              .append(" is not in the ordered dictionary.\n");
            sb.append("Preceding word: ");
            if (pred != null) sb.append(pred.getName());
            sb.append("\n");
            sb.append("Following word: ");
            if (succ != null) sb.append(succ.getName());
            return sb.toString();
        }

        StringBuilder out = new StringBuilder();

        // text is printed, other media are played/displayed
        for (int i = 0; i < list.size(); i++) {
            MultimediaItem item = list.get(i);
            int type = item.getType();

            if (type == 1) {
                if (out.length() > 0) out.append("\n");
                out.append(item.getContent());
            } else if (type == 2) {
                try {
                    SoundPlayer sp = new SoundPlayer();
                    sp.play(item.getContent());
                } catch (MultimediaException e) {
                    System.out.println(e.getMessage());
                }
            } else if (type == 3) {
                try {
                    PictureViewer pv = new PictureViewer();
                    pv.show(item.getContent());
                } catch (MultimediaException e) {
                    System.out.println(e.getMessage());
                }
            } else if (type == 4) {
                ShowHTML sh = new ShowHTML();
                sh.show(item.getContent());
            }
        }

        return out.toString();
    }

    private static String doRemove(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";
        String key = st.nextToken().toLowerCase();

        try {
            dictionary.remove(dictionary.getRoot(), key);
            return "";
        } catch (DictionaryException e) {
            return "No record in the ordered dictionary has key " + key + ".";
        }
    }

    private static String doDelete(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";
        String key = st.nextToken().toLowerCase();
        if (!st.hasMoreTokens()) return "Invalid command";
        int type = Integer.parseInt(st.nextToken());

        try {
            dictionary.remove(dictionary.getRoot(), key, type);
            return "";
        } catch (DictionaryException e) {
            return "No record in the ordered dictionary has key " + key + ".";
        }
    }

    private static String doAdd(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";
        String key = st.nextToken().toLowerCase();
        if (!st.hasMoreTokens()) return "Invalid command";
        String content = st.nextToken();
        if (!st.hasMoreTokens()) return "Invalid command";
        int type = Integer.parseInt(st.nextToken());

        dictionary.put(dictionary.getRoot(), key, content, type);
        return "";
    }

    private static String doNext(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";
        String key = st.nextToken().toLowerCase();
        if (!st.hasMoreTokens()) return "Invalid command";
        int d = Integer.parseInt(st.nextToken());

        StringBuilder sb = new StringBuilder();

        ArrayList<MultimediaItem> atKey =
                dictionary.get(dictionary.getRoot(), key);

        String currentKey;
        Data data;

        // if key exists, start at the node itself
        if (atKey != null && !atKey.isEmpty()) {
            currentKey = key;
            sb.append(currentKey);

            int count = 0;
            while (count < d &&
                   (data = dictionary.successor(dictionary.getRoot(),
                                               currentKey)) != null) {
                sb.append("\n").append(data.getName());
                currentKey = data.getName();
                count++;
            }
            return sb.toString();
        } else {
            // otherwise start at first successor
            data = dictionary.successor(dictionary.getRoot(), key);
            if (data == null) {
                return "There are no keys larger than or equal to " + key;
            }
            currentKey = data.getName();
            sb.append(currentKey);

            int count = 1;
            while (count < d &&
                   (data = dictionary.successor(dictionary.getRoot(),
                                               currentKey)) != null) {
                sb.append("\n").append(data.getName());
                currentKey = data.getName();
                count++;
            }
            return sb.toString();
        }
    }

    private static String doPrev(StringTokenizer st) {
        if (!st.hasMoreTokens()) return "Invalid command";
        String key = st.nextToken().toLowerCase();
        if (!st.hasMoreTokens()) return "Invalid command";
        int d = Integer.parseInt(st.nextToken());

        StringBuilder sb = new StringBuilder();

        ArrayList<MultimediaItem> atKey =
                dictionary.get(dictionary.getRoot(), key);

        String currentKey;
        Data data;

        if (atKey != null && !atKey.isEmpty()) {
            currentKey = key;
            sb.append(currentKey);

            int count = 0;
            while (count < d &&
                   (data = dictionary.predecessor(dictionary.getRoot(),
                                                 currentKey)) != null) {
                sb.append("\n").append(data.getName());
                currentKey = data.getName();
                count++;
            }
            return sb.toString();
        } else {
            data = dictionary.predecessor(dictionary.getRoot(), key);
            if (data == null) {
                return "There are no keys smaller than or equal to " + key;
            }
            currentKey = data.getName();
            sb.append(currentKey);

            int count = 1;
            while (count < d &&
                   (data = dictionary.predecessor(dictionary.getRoot(),
                                                 currentKey)) != null) {
                sb.append("\n").append(data.getName());
                currentKey = data.getName();
                count++;
            }
            return sb.toString();
        }
    }

    private static String doFirst() {
        Data d = dictionary.smallest(dictionary.getRoot());
        if (d == null) {
            return "The ordered dictionary is empty.";
        }
        return d.getName();
    }

    private static String doLast() {
        Data d = dictionary.largest(dictionary.getRoot());
        if (d == null) {
            return "The ordered dictionary is empty.";
        }
        return d.getName();
    }

    private static String doSize() {
        int n = dictionary.getNumInternalNodes();
        return "There are " + n + " keys in the ordered dictionary";
    }
}
