package com.careertrack.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.careertrack.exception.FileStorageException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class PdfFileValidatorTest {

    private final PdfFileValidator validator = new PdfFileValidator();
    private static final long MAX_BYTES = 5_242_880L;

    @Test
    void validate_acceptsGenuinePdf() {
        byte[] pdfBytes = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\n".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", pdfBytes);

        assertThatCode(() -> validator.validate(file, MAX_BYTES)).doesNotThrowAnyException();
    }

    @Test
    void validate_rejectsNonPdfExtension() {
        byte[] pdfBytes = "%PDF-1.4\n".getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile file = new MockMultipartFile(
                "file", "script.exe", "application/pdf", pdfBytes);

        assertThatThrownBy(() -> validator.validate(file, MAX_BYTES))
                .isInstanceOf(FileStorageException.class)
                .hasMessageContaining(".pdf");
    }

    @Test
    void validate_rejectsFakePdfMagicBytes() {
        byte[] textBytes = "NOT_A_REAL_PDF_FILE".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "fake.pdf", "application/pdf", textBytes);

        assertThatThrownBy(() -> validator.validate(file, MAX_BYTES))
                .isInstanceOf(FileStorageException.class)
                .hasMessageContaining("PDF signature");
    }

    @Test
    void validate_rejectsOversizedFile() {
        byte[] big = new byte[1024];
        big[0] = '%';
        big[1] = 'P';
        big[2] = 'D';
        big[3] = 'F';
        big[4] = '-';
        MockMultipartFile file = new MockMultipartFile(
                "file", "large.pdf", "application/pdf", big);

        assertThatThrownBy(() -> validator.validate(file, 500L))
                .isInstanceOf(FileStorageException.class)
                .hasMessageContaining("maximum limit");
    }
}
