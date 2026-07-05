import java.util.*;

class DocProfile {
    int docId;
    int termFreq;
    int docLength;
    double tf;
    double tfidf;
    
    DocProfile(int docId, int termFreq) {
        this.docId = docId;
        this.termFreq = termFreq;
        this.docLength = 0;
        this.tf = 0;
        this.tfidf = 0;
    }
}

class TermEntry {
    String term;
    DocProfile[] docs;
    int size;
    int capacity;
    int docFreq;
    double idf;
    
    TermEntry(String term) {
        this.term = term;
        this.capacity = 10;
        this.docs = new DocProfile[capacity];
        this.size = 0;
        this.docFreq = 0;
        this.idf = 0;
    }
    
    void addDoc(int docId) {
        for (int i = 0; i < size; i++) {
            if (docs[i].docId == docId) {
                docs[i].termFreq++;
                return;
            }
        }
        if (size >= capacity) {
            capacity *= 2;
            DocProfile[] newDocs = new DocProfile[capacity];
            for (int i = 0; i < size; i++) {
                newDocs[i] = docs[i];
            }
            docs = newDocs;
        }
        docs[size++] = new DocProfile(docId, 1);
        docFreq++;
    }
    
    DocProfile getProfile(int docId) {
        for (int i = 0; i < size; i++) {
            if (docs[i].docId == docId) return docs[i];
        }
        return null;
    }
    
    void computeTF() {
        for (int i = 0; i < size; i++) {
            if (docs[i].termFreq > 0) {
                docs[i].tf = 1 + Math.log(docs[i].termFreq);
            }
        }
    }
    
    void computeTFIDF() {
        for (int i = 0; i < size; i++) {
            docs[i].tfidf = docs[i].tf * idf;
        }
    }
}

public class InvertedIndex {
    HashMap<String, TermEntry> index;
    HashMap<Integer, Integer> docLengths;
    int totalDocs;
    
    public InvertedIndex() {
        index = new HashMap<>();
        docLengths = new HashMap<>();
        totalDocs = 0;
    }
    
    public void addTerm(String term, int docId) {
        TermEntry entry = index.get(term);
        if (entry == null) {
            entry = new TermEntry(term);
            index.put(term, entry);
        }
        entry.addDoc(docId);
    }
    
    public void setDocLength(int docId, int len) {
        docLengths.put(docId, len);
    }
    
    public void precompute() {
        for (TermEntry entry : index.values()) {
            for (int i = 0; i < entry.size; i++) {
                Integer len = docLengths.get(entry.docs[i].docId);
                if (len != null) {
                    entry.docs[i].docLength = len;
                }
            }
            entry.computeTF();
            if (entry.docFreq > 0) {
                entry.idf = Math.log((double) totalDocs / entry.docFreq);
            }
            entry.computeTFIDF();
        }
    }
    
    public LinkedList<Integer> getDocs(String term) {
        LinkedList<Integer> docs = new LinkedList<>();
        TermEntry entry = index.get(term);
        if (entry == null) return docs;
        for (int i = 0; i < entry.size; i++) {
            docs.add(entry.docs[i].docId);
        }
        return docs;
    }
    
    public double getTFIDF(String term, int docId) {
        TermEntry entry = index.get(term);
        if (entry == null) return 0;
        DocProfile p = entry.getProfile(docId);
        if (p == null) return 0;
        return p.tfidf;
    }
    
    public double getIDF(String term) {
        TermEntry entry = index.get(term);
        if (entry == null) return 0;
        return entry.idf;
    }
    
    public int getTermFreq(String term, int docId) {
        TermEntry entry = index.get(term);
        if (entry == null) return 0;
        DocProfile p = entry.getProfile(docId);
        if (p == null) return 0;
        return p.termFreq;
    }
    
    public int getDocFreq(String term) {
        TermEntry entry = index.get(term);
        if (entry == null) return 0;
        return entry.docFreq;
    }
    
    public DocProfile[] getAllProfiles(String term) {
        TermEntry entry = index.get(term);
        if (entry == null) return new DocProfile[0];
        DocProfile[] result = new DocProfile[entry.size];
        for (int i = 0; i < entry.size; i++) {
            result[i] = entry.docs[i];
        }
        return result;
    }
}
