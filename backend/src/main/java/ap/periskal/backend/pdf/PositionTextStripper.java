package ap.periskal.backend.pdf;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;

import java.io.IOException;
import java.util.*;

public class PositionTextStripper extends PDFTextStripper {
    private Set<String> targets;
    private final Map<String, TextPosition> foundPositions = new HashMap<>();

    public PositionTextStripper() throws IOException {
        setSortByPosition(true);
    }

    public Map<String, TextPosition> findTextPositions(PDDocument document, Set<String> placeholders)
            throws IOException {
        this.targets = new HashSet<>(placeholders);
        this.foundPositions.clear();
        getText(document);
        return foundPositions;
    }

    @Override
    protected void writeString(String string, List<TextPosition> textPositions) throws IOException {
        if (textPositions == null || textPositions.isEmpty())
            return;

        for (String placeholder : targets) {
            if (foundPositions.containsKey(placeholder))
                continue;

            StringBuilder sb = new StringBuilder();
            for (TextPosition pos : textPositions) {
                sb.append(pos.getUnicode());
            }
            String line = sb.toString();

            int index = line.indexOf(placeholder);
            if (index != -1 && index + placeholder.length() <= textPositions.size()) {

                TextPosition position = textPositions.get(index);
                foundPositions.put(placeholder, position);
            }
        }
    }
}
