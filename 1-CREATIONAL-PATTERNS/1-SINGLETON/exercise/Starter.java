// Singleton Practice Exercise — starter code. Each sales channel creates its own
// InvoiceNumberGenerator, so the same invoice number is issued twice. Refactor it
// so exactly one generator exists for the whole application.
// See README.md in this folder for the full task and requirements.

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

class InvoiceNumberGenerator {
    private int lastNumber = 1000;

    private InvoiceNumberGenerator() {
        System.out.println("Starting a new invoice sequence after " + lastNumber);
    }

    private static class Holder {
        static private final InvoiceNumberGenerator INSTANCE = new InvoiceNumberGenerator();
    }

    public static InvoiceNumberGenerator getInstance() {
        return Holder.INSTANCE;
    }

    public synchronized String next() {
        lastNumber++;
        return "INV-" + lastNumber;
    }
}

class WebCheckout {
    private final InvoiceNumberGenerator generator;

    public WebCheckout(InvoiceNumberGenerator generator) {
        this.generator = generator;
    }

    public void sell(String customer) {
        System.out.println("Web sale to " + customer + " -> " + generator.next());
    }
}

class PhoneSalesDesk {
    private final InvoiceNumberGenerator generator;

    public PhoneSalesDesk(InvoiceNumberGenerator generator) {
        this.generator = generator;
    }

    public void sell(String customer) {
        System.out.println("Phone sale to " + customer + " -> " + generator.next());
    }
}

public class Starter {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Shop is open");
        InvoiceNumberGenerator invoice = InvoiceNumberGenerator.getInstance();
        WebCheckout web = new WebCheckout(invoice);
        PhoneSalesDesk phone = new PhoneSalesDesk(invoice);

        web.sell("Alice");
        phone.sell("Bob");
        web.sell("Carol");
        phone.sell("Dave");

        
        Set<String> numbers = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int n = 0; n < 100; n++) {
                    numbers.add(InvoiceNumberGenerator.getInstance().next());
                }
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("Unique invoice numbers: " + numbers.size() + " (expected 1000)");
    }
}
