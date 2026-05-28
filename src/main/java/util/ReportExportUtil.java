package util;

import model.AppSettings;

import java.awt.Font;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ReportExportUtil {
    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 42;
    private static final FontRenderContext FONT_CONTEXT = new FontRenderContext(null, true, true);

    private ReportExportUtil() {
    }

    public static void exportExcel(Path path, LocalDate fromDate, LocalDate toDate, List<Object[]> rows, double total, String createdBy, AppSettings settings) throws IOException {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset=\"UTF-8\"></head><body>");
        html.append("<h2>BÁO CÁO THỐNG KÊ CHI TIÊU</h2>");
        html.append("<p>Từ ngày: ").append(SettingsManager.formatDate(fromDate, settings)).append("</p>");
        html.append("<p>Đến ngày: ").append(SettingsManager.formatDate(toDate, settings)).append("</p>");
        html.append("<table border='1' cellspacing='0' cellpadding='6'>");
        html.append("<tr><th>STT</th><th>Danh mục</th><th>Số tiền</th><th>Tỷ lệ (%)</th></tr>");

        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            html.append("<tr>")
                    .append("<td>").append(i + 1).append("</td>")
                    .append("<td>").append(escapeHtml(String.valueOf(row[0]))).append("</td>")
                    .append("<td>").append(SettingsManager.formatCurrency((double) row[1], settings)).append("</td>")
                    .append("<td>").append(String.format(Locale.US, "%.2f", (double) row[2])).append("</td>")
                    .append("</tr>");
        }

        html.append("</table>");
        html.append("<p><b>Tổng chi tiêu:</b> ").append(SettingsManager.formatCurrency(total, settings)).append("</p>");
        html.append("<p><b>Ngày lập báo cáo:</b> ").append(SettingsManager.formatDate(LocalDate.now(), settings)).append("</p>");
        html.append("<p><b>Người lập:</b> ").append(escapeHtml(createdBy)).append("</p>");
        html.append("</body></html>");

        Files.writeString(path, html.toString(), StandardCharsets.UTF_8);
    }

    public static void exportPdf(Path path, LocalDate fromDate, LocalDate toDate, List<Object[]> rows, double total, String createdBy, AppSettings settings) throws IOException {
        PdfFont pdfFont = PdfFont.load();
        List<PdfPage> pages = buildReportPages(fromDate, toDate, rows, total, createdBy, settings, pdfFont);
        Files.write(path, buildPdf(pages, pdfFont));
    }

    private static List<PdfPage> buildReportPages(LocalDate fromDate, LocalDate toDate, List<Object[]> rows, double total, String createdBy, AppSettings settings, PdfFont font) {
        List<PdfPage> pages = new ArrayList<>();
        PdfPage page = new PdfPage(font);
        pages.add(page);

        int y = 790;
        page.text("BÁO CÁO THỐNG KÊ CHI TIÊU", MARGIN, y, 18, true);
        y -= 30;
        page.text("Từ ngày: " + SettingsManager.formatDate(fromDate, settings), MARGIN, y, 11, false);
        page.text("Đến ngày: " + SettingsManager.formatDate(toDate, settings), 215, y, 11, false);
        page.text("Ngày lập: " + SettingsManager.formatDate(LocalDate.now(), settings), 390, y, 11, false);
        y -= 18;
        page.text("Người lập: " + createdBy, MARGIN, y, 11, false);
        y -= 22;
        page.text("Tổng chi tiêu: " + SettingsManager.formatCurrency(total, settings), MARGIN, y, 13, true);
        y -= 28;

        int[] colX = {MARGIN, 76, 330, 455};
        int[] colW = {34, 254, 125, 98};
        int headerHeight = 24;
        drawTableHeader(page, y, colX, colW, headerHeight);
        y -= headerHeight;

        if (rows.isEmpty()) {
            page.text("Không có dữ liệu trong khoảng thời gian đã chọn.", MARGIN + 8, y - 18, 11, false);
        } else {
            for (int i = 0; i < rows.size(); i++) {
                if (y < 85) {
                    page = new PdfPage(font);
                    pages.add(page);
                    y = 790;
                    drawTableHeader(page, y, colX, colW, headerHeight);
                    y -= headerHeight;
                }

                Object[] row = rows.get(i);
                String category = String.valueOf(row[0]);
                String amount = SettingsManager.formatCurrency((double) row[1], settings);
                String ratio = String.format(Locale.US, "%.2f%%", (double) row[2]);
                List<String> categoryLines = wrapText(category, font, 10, colW[1] - 10);
                int rowHeight = Math.max(26, 14 * categoryLines.size() + 10);

                page.rect(MARGIN, y - rowHeight, PAGE_WIDTH - MARGIN * 2, rowHeight, false);
                for (int c = 1; c < colX.length; c++) {
                    page.line(colX[c], y, colX[c], y - rowHeight);
                }

                page.text(String.valueOf(i + 1), colX[0] + 8, y - 17, 10, false);
                int categoryY = y - 17;
                for (String line : categoryLines) {
                    page.text(line, colX[1] + 6, categoryY, 10, false);
                    categoryY -= 14;
                }
                page.text(amount, colX[2] + 6, y - 17, 10, false);
                page.text(ratio, colX[3] + 6, y - 17, 10, false);
                y -= rowHeight;
            }
        }

        for (int i = 0; i < pages.size(); i++) {
            pages.get(i).text("Trang " + (i + 1) + "/" + pages.size(), PAGE_WIDTH - 90, 34, 9, false);
        }

        return pages;
    }

    private static void drawTableHeader(PdfPage page, int y, int[] colX, int[] colW, int height) {
        page.rect(MARGIN, y - height, PAGE_WIDTH - MARGIN * 2, height, true);
        for (int c = 1; c < colX.length; c++) {
            page.line(colX[c], y, colX[c], y - height);
        }
        page.text("STT", colX[0] + 8, y - 16, 10, true);
        page.text("Danh mục", colX[1] + 6, y - 16, 10, true);
        page.text("Số tiền", colX[2] + 6, y - 16, 10, true);
        page.text("Tỷ lệ", colX[3] + 6, y - 16, 10, true);
    }

    private static List<String> wrapText(String text, PdfFont font, int fontSize, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String word : text.split("\\s+")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (font.width(candidate, fontSize) <= maxWidth || current.isEmpty()) {
                current.setLength(0);
                current.append(candidate);
            } else {
                lines.add(current.toString());
                current.setLength(0);
                current.append(word);
            }
        }

        if (!current.isEmpty()) {
            lines.add(current.toString());
        }
        return lines;
    }

    private static byte[] buildPdf(List<PdfPage> pages, PdfFont font) throws IOException {
        List<byte[]> objects = new ArrayList<>();
        int pageCount = pages.size();
        int pagesObjectId = 2;
        int firstPageObjectId = 3;
        int firstContentObjectId = firstPageObjectId + pageCount;
        int fontObjectId = firstContentObjectId + pageCount;
        int descendantFontObjectId = fontObjectId + 1;
        int fontDescriptorObjectId = fontObjectId + 2;
        int fontFileObjectId = fontObjectId + 3;
        int toUnicodeObjectId = fontObjectId + 4;

        objects.add(ascii("<< /Type /Catalog /Pages " + pagesObjectId + " 0 R >>"));

        StringBuilder kids = new StringBuilder("[");
        for (int i = 0; i < pageCount; i++) {
            kids.append(firstPageObjectId + i).append(" 0 R ");
        }
        kids.append("]");
        objects.add(ascii("<< /Type /Pages /Kids " + kids + " /Count " + pageCount + " >>"));

        for (int i = 0; i < pageCount; i++) {
            int contentObjectId = firstContentObjectId + i;
            objects.add(ascii("<< /Type /Page /Parent " + pagesObjectId + " 0 R /MediaBox [0 0 " + PAGE_WIDTH + " " + PAGE_HEIGHT + "] /Contents " + contentObjectId + " 0 R /Resources << /Font << /F1 " + fontObjectId + " 0 R >> >> >>"));
        }

        for (PdfPage page : pages) {
            byte[] content = page.content().getBytes(StandardCharsets.US_ASCII);
            objects.add(stream(content, "<< /Length " + content.length + " >>"));
        }

        objects.add(ascii("<< /Type /Font /Subtype /Type0 /BaseFont /SegoeUI /Encoding /Identity-H /DescendantFonts [" + descendantFontObjectId + " 0 R] /ToUnicode " + toUnicodeObjectId + " 0 R >>"));
        objects.add(ascii("<< /Type /Font /Subtype /CIDFontType2 /BaseFont /SegoeUI /CIDSystemInfo << /Registry (Adobe) /Ordering (Identity) /Supplement 0 >> /FontDescriptor " + fontDescriptorObjectId + " 0 R /CIDToGIDMap /Identity /DW 500 /W " + font.widthArray() + " >>"));
        objects.add(ascii("<< /Type /FontDescriptor /FontName /SegoeUI /Flags 32 /FontBBox [" + font.fontBBox() + "] /ItalicAngle 0 /Ascent 928 /Descent -236 /CapHeight 700 /StemV 80 /FontFile2 " + fontFileObjectId + " 0 R >>"));
        objects.add(stream(font.bytes(), "<< /Length " + font.bytes().length + " /Length1 " + font.bytes().length + " >>"));

        byte[] toUnicode = font.toUnicodeCMap().getBytes(StandardCharsets.US_ASCII);
        objects.add(stream(toUnicode, "<< /Length " + toUnicode.length + " >>"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write("%PDF-1.4\n%\u00E2\u00E3\u00CF\u00D3\n".getBytes(StandardCharsets.ISO_8859_1));
        List<Integer> offsets = new ArrayList<>();
        offsets.add(0);
        for (int i = 0; i < objects.size(); i++) {
            offsets.add(out.size());
            out.write((i + 1 + " 0 obj\n").getBytes(StandardCharsets.US_ASCII));
            out.write(objects.get(i));
            out.write("\nendobj\n".getBytes(StandardCharsets.US_ASCII));
        }

        int xref = out.size();
        out.write(("xref\n0 " + (objects.size() + 1) + "\n").getBytes(StandardCharsets.US_ASCII));
        out.write("0000000000 65535 f \n".getBytes(StandardCharsets.US_ASCII));
        for (int i = 1; i < offsets.size(); i++) {
            out.write(String.format(Locale.US, "%010d 00000 n \n", offsets.get(i)).getBytes(StandardCharsets.US_ASCII));
        }
        out.write(("trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF").getBytes(StandardCharsets.US_ASCII));
        return out.toByteArray();
    }

    private static byte[] ascii(String value) {
        return value.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] stream(byte[] content, String dictionary) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(dictionary.getBytes(StandardCharsets.US_ASCII));
        out.write("\nstream\n".getBytes(StandardCharsets.US_ASCII));
        out.write(content);
        out.write("\nendstream".getBytes(StandardCharsets.US_ASCII));
        return out.toByteArray();
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static final class PdfPage {
        private final PdfFont font;
        private final StringBuilder content = new StringBuilder();

        private PdfPage(PdfFont font) {
            this.font = font;
        }

        private void text(String text, int x, int y, int fontSize, boolean bold) {
            content.append("BT /F1 ").append(fontSize).append(" Tf ")
                    .append(bold ? "0 0 0 rg " : "0.12 0.12 0.12 rg ")
                    .append(x).append(" ").append(y).append(" Td <")
                    .append(font.encode(text)).append("> Tj ET\n");
        }

        private void rect(int x, int y, int width, int height, boolean filled) {
            if (filled) {
                content.append("0.90 0.94 0.98 rg ").append(x).append(" ").append(y).append(" ").append(width).append(" ").append(height).append(" re f\n");
            }
            content.append("0.70 0.76 0.82 RG 0.6 w ").append(x).append(" ").append(y).append(" ").append(width).append(" ").append(height).append(" re S\n");
        }

        private void line(int x1, int y1, int x2, int y2) {
            content.append("0.70 0.76 0.82 RG 0.6 w ").append(x1).append(" ").append(y1).append(" m ").append(x2).append(" ").append(y2).append(" l S\n");
        }

        private String content() {
            return content.toString();
        }
    }

    private static final class PdfFont {
        private final byte[] bytes;
        private final Font awtFont;
        private final Map<Integer, String> glyphToUnicode = new LinkedHashMap<>();
        private final Map<Integer, Integer> glyphWidths = new LinkedHashMap<>();

        private PdfFont(byte[] bytes, Font awtFont) {
            this.bytes = bytes;
            this.awtFont = awtFont;
        }

        private static PdfFont load() throws IOException {
            List<Path> candidates = List.of(
                    Path.of("C:\\Windows\\Fonts\\segoeui.ttf"),
                    Path.of("C:\\Windows\\Fonts\\arial.ttf"),
                    Path.of("C:\\Windows\\Fonts\\tahoma.ttf")
            );

            for (Path candidate : candidates) {
                if (Files.exists(candidate)) {
                    byte[] bytes = Files.readAllBytes(candidate);
                    try {
                        return new PdfFont(bytes, Font.createFont(Font.TRUETYPE_FONT, candidate.toFile()));
                    } catch (Exception e) {
                        throw new IOException("Khong the doc font de xuat PDF: " + candidate, e);
                    }
                }
            }

            throw new IOException("Khong tim thay font Windows ho tro tieng Viet de xuat PDF.");
        }

        private String encode(String text) {
            GlyphVector glyphVector = awtFont.createGlyphVector(FONT_CONTEXT, text);
            GlyphVector widthVector = awtFont.deriveFont(1000f).createGlyphVector(FONT_CONTEXT, text);
            int charIndex = 0;
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < glyphVector.getNumGlyphs(); i++) {
                int glyphCode = glyphVector.getGlyphCode(i);
                int width = Math.max(1, Math.round(widthVector.getGlyphMetrics(i).getAdvanceX()));
                String unicode = "";
                if (charIndex < text.length()) {
                    int codePoint = text.codePointAt(charIndex);
                    unicode = new String(Character.toChars(codePoint));
                    charIndex += Character.charCount(codePoint);
                }
                glyphToUnicode.putIfAbsent(glyphCode, unicode);
                glyphWidths.putIfAbsent(glyphCode, width);
                hex.append(String.format(Locale.US, "%04X", glyphCode));
            }
            return hex.toString();
        }

        private int width(String text, int fontSize) {
            Rectangle2D bounds = awtFont.deriveFont((float) fontSize).getStringBounds(text, FONT_CONTEXT);
            return (int) Math.ceil(bounds.getWidth());
        }

        private byte[] bytes() {
            return bytes;
        }

        private String fontBBox() {
            Rectangle2D bounds = awtFont.getMaxCharBounds(FONT_CONTEXT);
            return String.format(Locale.US, "%.0f %.0f %.0f %.0f", bounds.getMinX() * 1000, bounds.getMinY() * 1000, bounds.getMaxX() * 1000, bounds.getMaxY() * 1000);
        }

        private String toUnicodeCMap() {
            StringBuilder cmap = new StringBuilder();
            cmap.append("/CIDInit /ProcSet findresource begin\n")
                    .append("12 dict begin\nbegincmap\n")
                    .append("/CIDSystemInfo << /Registry (Adobe) /Ordering (UCS) /Supplement 0 >> def\n")
                    .append("/CMapName /SegoeUI-UCS def\n/CMapType 2 def\n")
                    .append("1 begincodespacerange\n<0000> <FFFF>\nendcodespacerange\n");

            List<Map.Entry<Integer, String>> entries = new ArrayList<>(glyphToUnicode.entrySet());
            for (int i = 0; i < entries.size(); i += 100) {
                int count = Math.min(100, entries.size() - i);
                cmap.append(count).append(" beginbfchar\n");
                for (int j = 0; j < count; j++) {
                    Map.Entry<Integer, String> entry = entries.get(i + j);
                    cmap.append("<").append(String.format(Locale.US, "%04X", entry.getKey())).append("> <")
                            .append(unicodeHex(entry.getValue())).append(">\n");
                }
                cmap.append("endbfchar\n");
            }

            cmap.append("endcmap\nCMapName currentdict /CMap defineresource pop\nend\nend");
            return cmap.toString();
        }

        private String widthArray() {
            StringBuilder widths = new StringBuilder("[");
            for (Map.Entry<Integer, Integer> entry : glyphWidths.entrySet()) {
                widths.append(entry.getKey()).append(" [").append(entry.getValue()).append("] ");
            }
            widths.append("]");
            return widths.toString();
        }

        private static String unicodeHex(String value) {
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < value.length(); i++) {
                hex.append(String.format(Locale.US, "%04X", (int) value.charAt(i)));
            }
            return hex.toString();
        }
    }
}
