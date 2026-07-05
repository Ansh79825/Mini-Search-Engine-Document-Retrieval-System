import java.util.*;
import java.io.*;
import java.nio.file.*;

class SearchResult {
    int docId;
    String filePath;
    String excerpt;
    double score;

    SearchResult(int docId, String filePath, String excerpt, double score) {
        this.docId = docId;
        this.filePath = filePath;
        this.excerpt = excerpt;
        this.score = score;
    }
}

public class SearchEngine {
    HashMap<Integer, Document> documents;
    InvertedIndex index;
    TFIDFCalculator tfidf;
    Tokenizer tokenizer;
    Lemmatizer lemmatizer;
    PorterStemmer stemmer;
    int docCounter;

    public SearchEngine() {
        documents = new HashMap<>();
        index = new InvertedIndex();
        tfidf = new TFIDFCalculator(index);
        tokenizer = new Tokenizer();
        lemmatizer = new Lemmatizer();
        stemmer = new PorterStemmer();
        docCounter = 0;
    }

    public void loadFiles(String path) {
        File root = new File(path);
        if (!root.exists()) {
            System.out.println("Path not found: " + path);
            return;
        }
        loadDir(root);
        index.totalDocs = docCounter;
        System.out.println("Loaded " + docCounter + " files");
        System.out.println("Precomputing TF-IDF values...");
        index.precompute();
        System.out.println("Index ready. Unique terms: " + index.index.size());
    }

    void loadDir(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                loadDir(f);
            } else {
                loadFile(f);
            }
        }
    }

    void loadFile(File f) {
        try {
            String content = new String(Files.readAllBytes(f.toPath()));
            docCounter++;
            Document doc = new Document(docCounter, f.getAbsolutePath(), content);
            documents.put(docCounter, doc);
            
            LinkedList<String> tokens = tokenizer.tokenizeAndFilter(content);
            LinkedList<String> lemmas = lemmatizer.lemmatizeAll(tokens);
            LinkedList<String> stems = new LinkedList<>();
            for (String t : lemmas) {
                stems.add(stemmer.stem(t));
            }
            
            doc.termCount = stems.size();
            index.setDocLength(docCounter, stems.size());
            
            for (String term : stems) {
                index.addTerm(term, docCounter);
            }
            
            if (docCounter % 1000 == 0) {
                System.out.println("Indexed " + docCounter + " files");
            }
        } catch (Exception e) {
        }
    }

    public LinkedList<SearchResult> search(String query) {
        LinkedList<String> tokens = tokenizer.tokenizeAndFilter(query);
        LinkedList<String> lemmas = lemmatizer.lemmatizeAll(tokens);
        LinkedList<String> queryTerms = new LinkedList<>();
        for (String t : lemmas) {
            queryTerms.add(stemmer.stem(t));
        }

        HashMap<Integer, Double> scores = new HashMap<>();
        HashSet<Integer> candidates = new HashSet<>();

        for (String term : queryTerms) {
            LinkedList<Integer> docs = index.getDocs(term);
            candidates.addAll(docs);
        }

        for (Integer docId : candidates) {
            double s = tfidf.score(queryTerms, docId);
            if (s > 0) {
                scores.put(docId, s);
            }
        }

        LinkedList<Map.Entry<Integer, Double>> sorted = new LinkedList<>(scores.entrySet());
        for (int i = 0; i < sorted.size() - 1; i++) {
            for (int j = i + 1; j < sorted.size(); j++) {
                if (sorted.get(j).getValue() > sorted.get(i).getValue()) {
                    Map.Entry<Integer, Double> temp = sorted.get(i);
                    sorted.set(i, sorted.get(j));
                    sorted.set(j, temp);
                }
            }
        }

        LinkedList<SearchResult> results = new LinkedList<>();
        int count = 0;
        for (Map.Entry<Integer, Double> e : sorted) {
            if (count++ >= 5) break;
            Document doc = documents.get(e.getKey());
            String excerpt = getExcerpt(doc.content, queryTerms);
            results.add(new SearchResult(e.getKey(), doc.filePath, excerpt, e.getValue()));
        }
        return results;
    }

    String getExcerpt(String content, LinkedList<String> queryTerms) {
        String[] lines = content.split("\n");
        int bestLine = -1;
        int bestScore = 0;
        
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            String lineLower = line.toLowerCase();
            if (isHeader(line)) continue;
            if (line.length() < 10) continue;
            
            int score = 0;
            for (String term : queryTerms) {
                if (lineLower.contains(term)) score += 2;
            }
            if (line.length() > 30) score++;
            
            if (score > bestScore) {
                bestScore = score;
                bestLine = i;
            }
        }
        
        if (bestLine == -1) {
            for (int i = 0; i < lines.length; i++) {
                if (!isHeader(lines[i]) && lines[i].trim().length() > 20) {
                    bestLine = i;
                    break;
                }
            }
        }
        
        if (bestLine == -1) bestLine = 0;
        
        StringBuilder excerpt = new StringBuilder();
        excerpt.append("[Line ").append(bestLine + 1).append("] ");
        excerpt.append(lines[bestLine].trim());
        
        if (bestLine + 1 < lines.length && !isHeader(lines[bestLine + 1]) && lines[bestLine + 1].trim().length() > 0) {
            excerpt.append(" | [Line ").append(bestLine + 2).append("] ");
            excerpt.append(lines[bestLine + 1].trim());
        }
        
        String result = excerpt.toString();
        if (result.length() > 250) {
            result = result.substring(0, 247) + "...";
        }
        return result;
    }
    
    boolean isHeader(String line) {
        String l = line.trim().toLowerCase();
        if (l.startsWith("from:")) return true;
        if (l.startsWith("to:")) return true;
        if (l.startsWith("subject:")) return true;
        if (l.startsWith("date:")) return true;
        if (l.startsWith("newsgroups:")) return true;
        if (l.startsWith("path:")) return true;
        if (l.startsWith("xref:")) return true;
        if (l.startsWith("organization:")) return true;
        if (l.startsWith("lines:")) return true;
        if (l.startsWith("message-id:")) return true;
        if (l.startsWith("references:")) return true;
        if (l.startsWith("nntp-posting-host:")) return true;
        if (l.startsWith("reply-to:")) return true;
        if (l.startsWith("distribution:")) return true;
        if (l.startsWith("keywords:")) return true;
        if (l.startsWith("summary:")) return true;
        if (l.startsWith("expires:")) return true;
        if (l.startsWith("sender:")) return true;
        if (l.startsWith("followup-to:")) return true;
        if (l.startsWith("article-i.d.:")) return true;
        if (l.startsWith("originator:")) return true;
        if (l.startsWith("x-")) return true;
        return false;
    }
}
