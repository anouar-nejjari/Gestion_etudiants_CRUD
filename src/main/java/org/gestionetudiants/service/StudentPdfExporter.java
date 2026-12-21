package org.gestionetudiants.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.gestionetudiants.dao.model.Student;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;

public final class StudentPdfExporter {

    private static final float MARGIN = 28;
    private static final float ROW_HEIGHT = 22;
    private static final float HEADER_HEIGHT = 21;
    private static final float BOTTOM_MARGIN = 35;
    private static final PDType1Font REGULAR = PDType1Font.HELVETICA;
    private static final PDType1Font BOLD = PDType1Font.HELVETICA_BOLD;
    private static final String[] HEADERS = {
            "ID", "Nom", "Prénom", "Naissance", "Classe", "Filière"
    };
    private static final float[] COLUMN_WIDTHS = {32, 110, 110, 72, 93, 122};

    private StudentPdfExporter() {
    }

    public static byte[] create(List<Student> students, String search) throws IOException {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            int studentIndex = 0;
            int pageNumber = 1;
            do {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);
                try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                    float y = drawPageHeader(content, pageNumber, students.size(), search);
                    if (students.isEmpty() && pageNumber == 1) {
                        drawText(content, REGULAR, 10, MARGIN + 4, y - 15,
                                "Aucun étudiant trouvé.");
                    }
                    while (studentIndex < students.size()
                            && y - ROW_HEIGHT >= BOTTOM_MARGIN) {
                        drawStudentRow(content, students.get(studentIndex), y);
                        y -= ROW_HEIGHT;
                        studentIndex++;
                    }
                }
                pageNumber++;
            } while (studentIndex < students.size());
            document.save(output);
            return output.toByteArray();
        }
    }

    private static float drawPageHeader(PDPageContentStream content, int pageNumber,
                                        int totalStudents, String search) throws IOException {
        float pageWidth = PDRectangle.A4.getWidth();
        float y = PDRectangle.A4.getHeight() - MARGIN;
        drawText(content, BOLD, 16, MARGIN, y, "Liste des étudiants");
        y -= 18;
        String details = totalStudents + " étudiant(s)"
                + (search.isEmpty() ? "" : " — Recherche : " + search)
                + " — Page " + pageNumber;
        drawText(content, REGULAR, 9, MARGIN, y, fitText(details, REGULAR, 9, pageWidth - 2 * MARGIN));
        y -= 17;

        content.setNonStrokingColor(38, 55, 75);
        content.addRect(MARGIN, y - HEADER_HEIGHT, pageWidth - 2 * MARGIN, HEADER_HEIGHT);
        content.fill();

        float x = MARGIN;
        for (int i = 0; i < HEADERS.length; i++) {
            drawText(content, BOLD, 8, x + 4, y - 14, HEADERS[i], 255, 255, 255);
            x += COLUMN_WIDTHS[i];
        }
        return y - HEADER_HEIGHT;
    }

    private static void drawStudentRow(PDPageContentStream content, Student student, float y)
            throws IOException {
        content.setStrokingColor(210, 216, 222);
        content.moveTo(MARGIN, y - ROW_HEIGHT);
        content.lineTo(PDRectangle.A4.getWidth() - MARGIN, y - ROW_HEIGHT);
        content.stroke();

        String date = student.getDateBirthStudent() == null ? ""
                : new SimpleDateFormat("dd/MM/yyyy").format(student.getDateBirthStudent());
        String[] values = {
                Integer.toString(student.getId()),
                nullToEmpty(student.getLastNameStudent()),
                nullToEmpty(student.getFirstNameStudent()),
                date,
                student.getNomClasse() == null ? "Non affecté" : student.getNomClasse(),
                student.getNomFiliere() == null ? "Non affectée" : student.getNomFiliere()
        };

        float x = MARGIN;
        for (int i = 0; i < values.length; i++) {
            float width = COLUMN_WIDTHS[i] - 8;
            String text = fitText(values[i], REGULAR, 8, width);
            drawText(content, REGULAR, 8, x + 4, y - 14, text);
            x += COLUMN_WIDTHS[i];
        }
    }

    private static String fitText(String value, PDType1Font font, float fontSize, float maxWidth)
            throws IOException {
        String safeValue = toWinAnsi(value);
        if (font.getStringWidth(safeValue) / 1000 * fontSize <= maxWidth) {
            return safeValue;
        }

        StringBuilder shortened = new StringBuilder();
        for (int index = 0; index < safeValue.length();) {
            int codePoint = safeValue.codePointAt(index);
            String character = new String(Character.toChars(codePoint));
            String candidate = shortened + character + "...";
            if (font.getStringWidth(candidate) / 1000 * fontSize > maxWidth) {
                break;
            }
            shortened.append(character);
            index += Character.charCount(codePoint);
        }
        return shortened + "...";
    }

    private static String toWinAnsi(String value) throws IOException {
        StringBuilder result = new StringBuilder();
        for (int index = 0; index < value.length();) {
            int codePoint = value.codePointAt(index);
            String character = new String(Character.toChars(codePoint));
            try {
                REGULAR.getStringWidth(character);
                result.append(character);
            } catch (IllegalArgumentException e) {
                result.append('?');
            }
            index += Character.charCount(codePoint);
        }
        return result.toString();
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static void drawText(PDPageContentStream content, PDType1Font font, float fontSize,
                                 float x, float y, String text) throws IOException {
        drawText(content, font, fontSize, x, y, text, 0, 0, 0);
    }

    private static void drawText(PDPageContentStream content, PDType1Font font, float fontSize,
                                 float x, float y, String text, int red, int green, int blue)
            throws IOException {
        content.beginText();
        content.setNonStrokingColor(red, green, blue);
        content.setFont(font, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
    }
}
