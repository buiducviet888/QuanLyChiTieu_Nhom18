package util;

import model.AppSettings;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.List;

public final class ReportExportUtil {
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
                    .append("<td>").append(String.format("%.2f", (double) row[2])).append("</td>")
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
        StringBuilder content = new StringBuilder();
        int y = 780;

        y = appendPdfLine(content, "Bao cao thong ke chi tieu", 50, y, 16);
        y = appendPdfLine(content, "Tu ngay: " + sanitize(SettingsManager.formatDate(fromDate, settings)), 50, y - 10, 11);
        y = appendPdfLine(content, "Den ngay: " + sanitize(SettingsManager.formatDate(toDate, settings)), 50, y - 10, 11);
        y = appendPdfLine(content, "Nguoi lap: " + sanitize(createdBy), 50, y - 10, 11);
        y = appendPdfLine(content, "----------------------------------------------", 50, y - 10, 11);

        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            String line = (i + 1) + ". " + sanitize(String.valueOf(row[0])) + " - "
                    + sanitize(SettingsManager.formatCurrency((double) row[1], settings))
                    + " - " + String.format("%.2f%%", (double) row[2]);
            y = appendPdfLine(content, line, 50, y - 10, 10);
            if (y < 80) {
                break;
            }
        }

        y = appendPdfLine(content, "Tong chi tieu: " + sanitize(SettingsManager.formatCurrency(total, settings)), 50, y - 15, 12);
        y = appendPdfLine(content, "Ngay lap: " + sanitize(SettingsManager.formatDate(LocalDate.now(), settings)), 50, y - 10, 11);

        byte[] contentBytes = content.toString().getBytes(StandardCharsets.US_ASCII);
        StringBuilder pdf = new StringBuilder();
        pdf.append("%PDF-1.4\n");

        int offset1 = pdf.length();
        pdf.append("1 0 obj<< /Type /Catalog /Pages 2 0 R >>endobj\n");
        int offset2 = pdf.length();
        pdf.append("2 0 obj<< /Type /Pages /Kids [3 0 R] /Count 1 >>endobj\n");
        int offset3 = pdf.length();
        pdf.append("3 0 obj<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >>endobj\n");
        int offset4 = pdf.length();
        pdf.append("4 0 obj<< /Length ").append(contentBytes.length).append(" >>stream\n");
        pdf.append(new String(contentBytes, StandardCharsets.US_ASCII));
        pdf.append("endstream\nendobj\n");
        int offset5 = pdf.length();
        pdf.append("5 0 obj<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>endobj\n");
        int xref = pdf.length();
        pdf.append("xref\n0 6\n");
        pdf.append("0000000000 65535 f \n");
        pdf.append(String.format("%010d 00000 n \n", offset1));
        pdf.append(String.format("%010d 00000 n \n", offset2));
        pdf.append(String.format("%010d 00000 n \n", offset3));
        pdf.append(String.format("%010d 00000 n \n", offset4));
        pdf.append(String.format("%010d 00000 n \n", offset5));
        pdf.append("trailer<< /Size 6 /Root 1 0 R >>\nstartxref\n");
        pdf.append(xref).append("\n%%EOF");

        Files.writeString(path, pdf.toString(), StandardCharsets.US_ASCII);
    }

    private static int appendPdfLine(StringBuilder content, String text, int x, int y, int fontSize) {
        content.append("BT /F1 ").append(fontSize).append(" Tf ")
                .append(x).append(" ").append(y).append(" Td (")
                .append(escapePdf(text)).append(") Tj ET\n");
        return y;
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String escapePdf(String value) {
        return value.replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)");
    }

    private static String sanitize(String value) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'D');
    }
}
