import java.util.*;

public class Tokenizer {

    public LinkedList<String> tokenize(String text) {
        LinkedList<String> tokens = new LinkedList<>();
        if (text == null) return tokens;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                sb.append(Character.toLowerCase(c));
            } else {
                if (sb.length() > 0) {
                    tokens.add(sb.toString());
                    sb.setLength(0);
                }
            }
        }
        if (sb.length() > 0) tokens.add(sb.toString());
        return tokens;
    }

    public LinkedList<String> tokenizeAndFilter(String text) {
        LinkedList<String> tokens = tokenize(text);
        LinkedList<String> filtered = new LinkedList<>();
        for (String t : tokens) {
            if (t.length() > 2 && !Constants.STOP_WORDS.contains(t)) {
                filtered.add(t);
            }
        }
        return filtered;
    }
}
