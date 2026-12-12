// Fixed with enum

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

enum InvoiceNumberGeneratorEnum {

    INSTANCE;

    private int lastNumber = 1000;

    InvoiceNumberGeneratorEnum() {
        System.out.println("Starting a new invoice sequence after " + lastNumber);
    }

    public synchronized String next() {
        lastNumber++;
        return "INV-" + lastNumber;
    }
}

class EnumWebCheckout {
    private final InvoiceNumberGeneratorEnum generator;

    public EnumWebCheckout(InvoiceNumberGeneratorEnum generator) {
        this.generator = generator;
    }

    public void sell(String customer) {
        System.out.println("Web sale to " + customer + " -> " + generator.next());
    }
}

class EnumPhoneSalesDesk {
    private final InvoiceNumberGeneratorEnum generator;

    public EnumPhoneSalesDesk(InvoiceNumberGeneratorEnum generator) {
        this.generator = generator;
    }

    public void sell(String customer) {
        System.out.println("Phone sale to " + customer + " -> " + generator.next());
    }
}

public class StarterEnum {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Shop is open");
        InvoiceNumberGeneratorEnum invoice = InvoiceNumberGeneratorEnum.INSTANCE;
        EnumWebCheckout web = new EnumWebCheckout(invoice);
        EnumPhoneSalesDesk phone = new EnumPhoneSalesDesk(invoice);

        web.sell("Alice");
        phone.sell("Bob");
        web.sell("Carol");
        phone.sell("Dave");

        
        Set<String> numbers = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (int n = 0; n < 100; n++) {
                    numbers.add(InvoiceNumberGeneratorEnum.INSTANCE.next());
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
