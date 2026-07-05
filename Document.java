public class Document {
    int docId;
    String filePath;
    String content;
    String processedContent;
    int termCount;

    public Document(int docId, String filePath, String content) {
        this.docId = docId;
        this.filePath = filePath;
        this.content = content;
        this.termCount = 0;
    }
}
