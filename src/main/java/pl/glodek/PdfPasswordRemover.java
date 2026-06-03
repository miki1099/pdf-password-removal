package pl.glodek;

import org.apache.pdfbox.pdmodel.PDDocument;

import java.io.File;
import java.io.IOException;

public class PdfPasswordRemover {

    public void removePassword(File sourceFile, String password, File destinationFile) throws IOException {
        PDDocument document = null;
        try {
            document = PDDocument.load(sourceFile, password);

            if (!document.isEncrypted()) {
                throw new IllegalStateException("This PDF is not password-protected.");
            }

            document.setAllSecurityToBeRemoved(true);
            document.save(destinationFile);
        } finally {
            if (document != null) {
                try {
                    document.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
