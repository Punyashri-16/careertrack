package com.careertrack.validation;

import com.careertrack.exception.FileStorageException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Validates uploaded resume files for non-empty content, size constraints,
 * extension, MIME type, and actual PDF magic header bytes (%PDF-).
 */
@Component
public class PdfFileValidator {

    private static final byte[] PDF_MAGIC = new byte[] {0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

    public void validate(MultipartFile file, long maxBytes) {
        if (file == null || file.isEmpty()) {
            throw new FileStorageException("Please select a PDF resume file to upload.");
        }
        if (file.getSize() > maxBytes) {
            throw new FileStorageException("File size exceeds the maximum limit of 5 MB.");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new FileStorageException("Only PDF (.pdf) resume files are permitted.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).contains("pdf")) {
            throw new FileStorageException("Invalid file MIME type. Only application/pdf is allowed.");
        }

        try (InputStream is = file.getInputStream()) {
            byte[] header = new byte[PDF_MAGIC.length];
            int read = is.read(header);
            if (read < PDF_MAGIC.length) {
                throw new FileStorageException("Uploaded file is corrupted or not a valid PDF document.");
            }
            for (int i = 0; i < PDF_MAGIC.length; i++) {
                if (header[i] != PDF_MAGIC[i]) {
                    throw new FileStorageException("File content is not a valid PDF signature (%PDF-).");
                }
            }
        } catch (IOException ex) {
            throw new FileStorageException("Could not read uploaded file for validation.", ex);
        }
    }
}
