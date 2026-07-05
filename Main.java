import java.util.*;

public class Main {
    public static void main(String[] args) {
        SearchEngine engine = new SearchEngine();
        
        System.out.println("Loading files from: " + Constants.DATASET_PATH);
        long start = System.currentTimeMillis();
        engine.loadFiles(Constants.DATASET_PATH);
        long end = System.currentTimeMillis();
        System.out.println("Indexing took: " + (end - start) + "ms\n");
        
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.print("Enter query (or 'quit'): ");
            String query = scanner.nextLine().trim();
            
            if (query.equalsIgnoreCase("quit")) break;
            if (query.isEmpty()) continue;
            
            long searchStart = System.currentTimeMillis();
            LinkedList<SearchResult> results = engine.search(query);
            long searchEnd = System.currentTimeMillis();
            
            System.out.println("\nFound " + results.size() + " results in " + (searchEnd - searchStart) + "ms\n");
            
            int rank = 1;
            for (SearchResult r : results) {
                System.out.println("Rank " + rank + " [Score: " + String.format("%.4f", r.score) + "]");
                System.out.println("File: " + r.filePath);
                System.out.println("Excerpt: " + r.excerpt);
                System.out.println();
                rank++;
            }
        }
        
        scanner.close();
    }
}
