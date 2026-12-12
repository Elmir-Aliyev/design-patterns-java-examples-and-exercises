// Factory Practice Exercise — starter code. Two services export documents, and each
// one decides for itself how to handle every format. Refactor it so the format
// decision lives in one place (Simple Factory), then remove the switch (Factory Method).
// See README.md in this folder for the full task and requirements.

interface Exporter {
    public void export(String title, String content);
}

class PdfExporter implements Exporter {
    public void export(String title, String content) {
            System.out.println("[PDF] " + title);
            System.out.println("  " + content + " (laid out on A4 pages)");
    }
}

class CsvExporter implements Exporter {
        public void export(String title, String content) {
            System.out.println("[CSV] " + title);
            System.out.println("  " + content.replace(" ", ","));
    }
}

class JsonExporter implements Exporter {
    public void export(String title, String content) {
            System.out.println("[JSON] " + title);
            System.out.println("  {\"title\": \"" + title + "\", \"content\": \"" + content + "\"}");
    }
}
// XML: 1 new class, 1 new case in the factory, 0 service edits
class XmlExporter implements Exporter {
    public void export(String title, String content) {
        System.out.println("<report title=\"" + title + "\">" + content + "</report>");
    }
}

class ExporterFactory {
    public static Exporter createExporter(String format) {
        String upper = format.toUpperCase();
        switch (upper) {
            case "PDF":
                return new PdfExporter();
            case "CSV":
                return new CsvExporter();
            case "JSON":
                return new JsonExporter();
            case "XML":
                return new XmlExporter();
            default:
                throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }
}

class SalesReportService {

    public void exportReport(String format, String title, String content) {
        Exporter exp = ExporterFactory.createExporter(format);
        exp.export(title, content);
    }

}

class InvoiceService {

    public void downloadInvoice(String format, String title, String content) {
        Exporter exp = ExporterFactory.createExporter(format);
        exp.export(title, content);
    }
}

public class Starter {
    public static void main(String[] args) {
        SalesReportService reports = new SalesReportService();
        InvoiceService invoices = new InvoiceService();

        reports.exportReport("PDF", "Sales Q3", "north 120 south 95");
        reports.exportReport("CSV", "Sales Q3", "north 120 south 95");
        reports.exportReport("JSON", "Sales Q3", "north 120 south 95");

        invoices.downloadInvoice("CSV", "Invoice 1001", "laptop 1 mouse 2");

        try {
            invoices.downloadInvoice("JSON", "Invoice 1001", "laptop 1 mouse 2");
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }

        reports.exportReport("pdf", "Sales Q3", "north 120 south 95");
        reports.exportReport("XML", "Sales Q3", "north 120 south 95");

    }
}
