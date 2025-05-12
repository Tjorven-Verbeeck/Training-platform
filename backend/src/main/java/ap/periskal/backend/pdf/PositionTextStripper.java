package ap.periskal.backend.pdf;

import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.IOException;
import java.io.Writer;
import java.util.*;

public class PositionTextStripper extends PDFTextStripper {

    private Set<String> searchTerms;
    private final Map<String, TextPosition> foundPositions = new HashMap<>();

    public PositionTextStripper() throws IOException {
        super.setSortByPosition(true);
    }

    public Map<String, TextPosition> findTextPositions(PDDocument document, Set<String> terms) throws IOException {
        this.searchTerms = new HashSet<>(terms);
        this.foundPositions.clear();

        for (int pageNum = 0; pageNum < document.getNumberOfPages(); pageNum++) {
            setStartPage(pageNum + 1);
            setEndPage(pageNum + 1);
            writeText(document, new DummyWriter());

            if (foundPositions.keySet().containsAll(searchTerms)) {
                break;
            }
        }

        return foundPositions;
    }

    @Override
    protected void writeString(String text, List<TextPosition> textPositions) throws IOException {

        for (String term : searchTerms) {
            if (!foundPositions.containsKey(term) && text.contains(term)) {

                for (int i = 0; i < textPositions.size(); i++) {
                    StringBuilder candidate = new StringBuilder();

                    for (int j = 0; j < term.length(); j++) {

                        if (i + j < textPositions.size()) {
                            candidate.append(textPositions.get(i + j).getUnicode());
                        }
                    }

                    if (candidate.toString().equals(term)) {
                        foundPositions.put(term, textPositions.get(i));
                        break;
                    }
                }
            }
        }
    }

    private static class DummyWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) {
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }
}