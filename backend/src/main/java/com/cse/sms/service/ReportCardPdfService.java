package com.cse.sms.service;

import com.cse.sms.dto.ReportCardResponse;
import com.cse.sms.dto.ReportCardSubjectResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/** Creates a printable PDF report card from an already-authorized report card DTO. */
@Service
public class ReportCardPdfService {

    private static final float LEFT = 40f;
    private static final float TOP = 800f;
    private static final float LINE_HEIGHT = 16f;
    private static final int ROWS_PER_PAGE = 30;

    private static final float[] COLUMN_WIDTHS = {60f, 190f, 30f, 70f, 45f, 50f, 60f};

    public byte[] generate(ReportCardResponse report) throws IOException {
        List<ReportCardSubjectResponse> subjects = report.getSubjects() == null
                ? List.of()
                : report.getSubjects();
        int pageCount = Math.max(1, (subjects.size() + ROWS_PER_PAGE - 1) / ROWS_PER_PAGE);

        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (int pageNumber = 0; pageNumber < pageCount; pageNumber++) {
                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    float y = TOP;
                    if (pageNumber == 0) {
                        y = drawCentered(content, "STUDENT MANAGEMENT SYSTEM", y, 16f, PDType1Font.HELVETICA_BOLD);
                        y = drawCentered(content, "REPORT CARD", y - 6f, 13f, PDType1Font.HELVETICA_BOLD);
                        y -= 12f;
                        y = drawLine(content, "Student: " + safe(report.getStudentName()), y);
                        y = drawLine(content, "Roll number: " + safe(report.getRollNumber()), y);
                        y = drawLine(content, "Course: " + safe(report.getCourseName()), y);
                        y = drawLine(
                                content,
                                "Academic year: " + safe(report.getAcademicYear())
                                        + "    Semester: " + safe(report.getSemester()),
                                y
                        );
                        y -= 6f;
                    } else {
                        y = drawCentered(content, "REPORT CARD (continued)", y, 13f, PDType1Font.HELVETICA_BOLD);
                        y -= 8f;
                    }

                    y = drawCells(
                            content, y,
                            new String[]{"Code", "Subject", "Cr", "Obtained", "Max", "%", "Grade"},
                            true
                    );

                    int from = pageNumber * ROWS_PER_PAGE;
                    int to = Math.min(from + ROWS_PER_PAGE, subjects.size());
                    for (int index = from; index < to; index++) {
                        ReportCardSubjectResponse row = subjects.get(index);
                        y = drawCells(content, y, new String[]{
                                safe(row.getSubjectCode()),
                                safe(row.getSubjectName()),
                                safe(row.getCredits()),
                                safe(row.getMarksObtained()),
                                safe(row.getMaximumMarks()),
                                safe(row.getPercentage()) + "%",
                                safe(row.getGrade())
                        }, false);
                    }

                    if (pageNumber == pageCount - 1) {
                        y -= 8f;
                        y = drawLine(content, "Total marks: " + safe(report.getTotalMarksObtained())
                                + " / " + safe(report.getTotalMaximumMarks()), y);
                        y = drawLine(content, "Overall percentage: " + safe(report.getOverallPercentage()) + "%", y);
                        y = drawLine(content, "Overall grade: " + safe(report.getOverallGrade()), y);
                        drawLine(content, "GPA: " + safe(report.getGpa()), y);
                    }

                    drawFooter(content);
                }
            }
            document.save(out);
            return out.toByteArray();
        }
    }

    private float drawCentered(PDPageContentStream content, String text, float y, float size, PDFont font)
            throws IOException {
        float width = font.getStringWidth(text) / 1000f * size;
        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset((595f - width) / 2f, y);
        content.showText(text);
        content.endText();
        return y - LINE_HEIGHT;
    }

    private float drawLine(PDPageContentStream content, String text, float y) throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, 10f);
        content.newLineAtOffset(LEFT, y);
        content.showText(safe(text));
        content.endText();
        return y - LINE_HEIGHT;
    }

    private float drawCells(PDPageContentStream content, float y, String[] cells, boolean bold)
            throws IOException {
        PDFont font = bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA;
        float x = LEFT;
        for (int index = 0; index < cells.length; index++) {
            String text = truncate(cells[index], font, COLUMN_WIDTHS[index] - 6f);
            content.beginText();
            content.setFont(font, 9f);
            content.newLineAtOffset(x, y);
            content.showText(text);
            content.endText();
            x += COLUMN_WIDTHS[index];
        }
        return y - LINE_HEIGHT;
    }

    private void drawFooter(PDPageContentStream content) throws IOException {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA_OBLIQUE, 8f);
        content.newLineAtOffset(LEFT, 30f);
        content.showText("Generated by Student Management System. This is a computer-generated document.");
        content.endText();
    }

    private String truncate(String text, PDFont font, float maxWidth) throws IOException {
        String value = text == null ? "-" : text;
        while (font.getStringWidth(value) / 1000f * 9f > maxWidth && value.length() > 1) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    /** Standard PDF fonts cannot draw every Unicode character, so keep the text ASCII-safe. */
    private String safe(Object value) {
        if (value == null) {
            return "-";
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.stripTrailingZeros().toPlainString();
        }
        return String.valueOf(value)
                .chars()
                .map(character -> character > 31 && character < 127 ? character : '?')
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }
}
