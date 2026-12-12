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
class XmlExporter implements Exporter {
    public void export(String title, String content) {
        System.out.println("<report title=\"" + title + "\">" + content + "</report>");
    }
}

abstract class DocumentExport {
    protected abstract Exporter createExporter();

    public void run(String title, String content) {
        System.out.println("Preparing " + title +"...");
        Exporter exp = createExporter();
        exp.export(title , content);
        System.out.println("Done.");
    }
}

class PdfExport extends DocumentExport {
    @Override
    protected Exporter createExporter(){
        return new PdfExporter();
    }
}

class CsvExport extends DocumentExport {
    @Override
    protected Exporter createExporter(){
        return new CsvExporter();
    }
}

class JsonExport extends DocumentExport {
    @Override
    protected Exporter createExporter(){
        return new JsonExporter();
    }
}

class XmlExport extends DocumentExport {
    @Override
    protected Exporter createExporter(){
        return new XmlExporter();
    }
}

class SalesReportService {
    private final DocumentExport format;

    public SalesReportService(DocumentExport format){
        this.format = format;
    }

    public void exportReport(String title, String content){
        this.format.run(title, content);
    }

}

class InvoiceService {
    private final DocumentExport format;

    public InvoiceService(DocumentExport format){
        this.format = format;
    }

    public void downloadInvoice(String title, String content){
        this.format.run(title, content);
    }
}

public class StarterFactoryMethod {
    public static void main(String[] args) {

        SalesReportService reports = new SalesReportService(new PdfExport());
        InvoiceService invoices = new InvoiceService(new CsvExport());

        reports.exportReport("Sales Q3", "north 120 south 95");
        invoices.downloadInvoice("Invoice 1001", "laptop 1 mouse 2");

    }
}
