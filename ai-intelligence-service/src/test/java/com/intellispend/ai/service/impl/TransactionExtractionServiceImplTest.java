package com.intellispend.ai.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;

import com.intellispend.ai.dto.ExtractedTransactionDto;
import com.intellispend.common.enums.TransactionType;

class TransactionExtractionServiceImplTest {

    private final TransactionExtractionServiceImpl service = new TransactionExtractionServiceImpl();

    @Test
    void extractsStructuredTransactionFromNaturalLanguageUpiInput() {
        ExtractedTransactionDto dto = service.extractFromText("I spent 450 rupees on dinner yesterday using UPI");

        assertThat(dto.amount()).isEqualByComparingTo("450");
        assertThat(dto.type()).isEqualTo(TransactionType.EXPENSE);
        assertThat(dto.category()).isEqualTo("FOOD");
        assertThat(dto.description()).isEqualTo("Dinner");
        assertThat(dto.paymentMethod()).isEqualTo("UPI");
        assertThat(dto.occurredDate()).isEqualTo(LocalDate.now().minusDays(1));
        assertThat(dto.requiresConfirmation()).isFalse();
    }

    @Test
    void flagsUncertainTextForConfirmation() {
        ExtractedTransactionDto dto = service.extractFromText("Paid something at the corner shop");

        assertThat(dto.amount()).isNull();
        assertThat(dto.requiresConfirmation()).isTrue();
    }

    @Test
    void parsesCsvBankStatementRows() {
        String csv = """
                Date,Description,Amount,Type
                2026-12-01,Swiggy Lunch,320.50,DEBIT
                2026-12-02,Salary Credited,65000.00,CREDIT
                """;
        List<ExtractedTransactionDto> rows = service.extractFromCsv(csv);

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).category()).isEqualTo("FOOD");
        assertThat(rows.get(0).merchant()).isEqualTo("Swiggy");
        assertThat(rows.get(1).type()).isEqualTo(TransactionType.INCOME);
    }

    @Test
    void extractsTransactionsFromGeneratedPdf() throws Exception {
        byte[] pdfBytes;
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.newLineAtOffset(50, 700);
                cs.showText("Swiggy Dinner 450 rupees UPI");
                cs.endText();
            }
            doc.save(out);
            pdfBytes = out.toByteArray();
        }

        List<ExtractedTransactionDto> extracted = service.extractFromPdf(pdfBytes);
        assertThat(extracted).hasSize(1);
        assertThat(extracted.get(0).amount()).isEqualByComparingTo("450");
        assertThat(extracted.get(0).category()).isEqualTo("FOOD");
    }
}
