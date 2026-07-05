import java.util.*;

public class Lemmatizer {
    private HashMap<String, String> irregulars;

    public Lemmatizer() {
        irregulars = new HashMap<>();
        irregulars.put("ran", "run");
        irregulars.put("running", "run");
        irregulars.put("went", "go");
        irregulars.put("going", "go");
        irregulars.put("goes", "go");
        irregulars.put("gone", "go");
        irregulars.put("was", "be");
        irregulars.put("were", "be");
        irregulars.put("been", "be");
        irregulars.put("being", "be");
        irregulars.put("had", "have");
        irregulars.put("has", "have");
        irregulars.put("having", "have");
        irregulars.put("did", "do");
        irregulars.put("does", "do");
        irregulars.put("doing", "do");
        irregulars.put("said", "say");
        irregulars.put("says", "say");
        irregulars.put("saying", "say");
        irregulars.put("made", "make");
        irregulars.put("makes", "make");
        irregulars.put("making", "make");
        irregulars.put("took", "take");
        irregulars.put("takes", "take");
        irregulars.put("taking", "take");
        irregulars.put("taken", "take");
        irregulars.put("came", "come");
        irregulars.put("comes", "come");
        irregulars.put("coming", "come");
        irregulars.put("got", "get");
        irregulars.put("gets", "get");
        irregulars.put("getting", "get");
        irregulars.put("gave", "give");
        irregulars.put("gives", "give");
        irregulars.put("giving", "give");
        irregulars.put("given", "give");
        irregulars.put("knew", "know");
        irregulars.put("knows", "know");
        irregulars.put("knowing", "know");
        irregulars.put("known", "know");
        irregulars.put("thought", "think");
        irregulars.put("thinks", "think");
        irregulars.put("thinking", "think");
        irregulars.put("saw", "see");
        irregulars.put("sees", "see");
        irregulars.put("seeing", "see");
        irregulars.put("seen", "see");
        irregulars.put("better", "good");
        irregulars.put("best", "good");
        irregulars.put("worse", "bad");
        irregulars.put("worst", "bad");
        irregulars.put("children", "child");
        irregulars.put("men", "man");
        irregulars.put("women", "woman");
        irregulars.put("people", "person");
        irregulars.put("feet", "foot");
        irregulars.put("teeth", "tooth");
        irregulars.put("mice", "mouse");
        irregulars.put("geese", "goose");
    }

    public String lemmatize(String word) {
        if (word == null || word.length() < 3) return word;
        if (irregulars.containsKey(word)) return irregulars.get(word);
        if (word.endsWith("ies") && word.length() > 4) return word.substring(0, word.length() - 3) + "y";
        if (word.endsWith("es") && word.length() > 4) return word.substring(0, word.length() - 2);
        if (word.endsWith("s") && !word.endsWith("ss") && word.length() > 3) return word.substring(0, word.length() - 1);
        if (word.endsWith("ed") && word.length() > 4) return word.substring(0, word.length() - 2);
        if (word.endsWith("ing") && word.length() > 5) return word.substring(0, word.length() - 3);
        if (word.endsWith("ly") && word.length() > 4) return word.substring(0, word.length() - 2);
        return word;
    }

    public LinkedList<String> lemmatizeAll(LinkedList<String> tokens) {
        LinkedList<String> result = new LinkedList<>();
        for (String t : tokens) {
            result.add(lemmatize(t));
        }
        return result;
    }
}
