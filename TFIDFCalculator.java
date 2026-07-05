import java.util.*;

public class TFIDFCalculator {
    InvertedIndex index;

    public TFIDFCalculator(InvertedIndex index) {
        this.index = index;
    }

    public double score(LinkedList<String> queryTerms, int docId) {
        double s = 0;
        for (String t : queryTerms) {
            s += index.getTFIDF(t, docId);
        }
        return s;
    }
    
    public double idf(String term) {
        return index.getIDF(term);
    }
}
