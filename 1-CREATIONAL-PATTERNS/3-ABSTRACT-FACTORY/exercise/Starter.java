import java.util.ArrayList;
import java.util.List;
// Abstract Factory Practice Exercise — starter code. UploadService picks its file
// storage and its message queue separately, from two different settings, so it can
// end up storing a file in one cloud and announcing it on another. Refactor it so a
// single cloud provider supplies a consistent family of services.
// See README.md in this folder for the full task and requirements.


interface FileStorage {
    public String store(String fileName);
}

interface MessageQueue {
   public void publish(String message);
}

class S3Storage implements FileStorage {
    public String store(String fileName) {
    String location = "s3://uploads/" + fileName;
    System.out.println("AWS S3: stored " + location);
    return location;
}
}

class SqsQueue implements MessageQueue {
   public void publish(String message) {
        System.out.println("AWS SQS: published \"" + message + "\"");
    }
}

class AzureBlobStorage implements FileStorage {
   public String store(String fileName) {
        String location = "https://uploads.blob.core.windows.net/" + fileName;
        System.out.println("Azure Blob Storage: stored " + location);
        return location;
    }
}

class AzureQueue implements MessageQueue {
   public void publish(String message) {
        System.out.println("Azure Queue Storage: published \"" + message + "\"");
    }
}

interface CloudFactory {
    FileStorage createStorage();
    MessageQueue createQueue();
    AuditLog createAuditLog();
}

class AwsFactory implements CloudFactory {
   public FileStorage createStorage(){
        return new S3Storage();
    }
   public MessageQueue createQueue(){
        return new SqsQueue();
    }
    public AuditLog createAuditLog(){
        return new CloudTrailLog();
    }
}

class AzureFactory implements CloudFactory {
   public FileStorage createStorage(){
        return new AzureBlobStorage();
    }
   public MessageQueue createQueue(){
        return new AzureQueue();
    }
    public AuditLog createAuditLog(){
        return new AzureMonitorLog();
    }
}

// Adding GCP changed no existing class. Only 3 new classes were added.

class GcsStorage implements FileStorage {
    public String store(String fileName) {
        String location = "gs://uploads/" + fileName;
        System.out.println("Google Cloud Storage: stored " + location);
    return location;
  }
}

class PubSubQueue implements MessageQueue {
    public void publish(String message) {
        System.out.println("Google Pub/Sub: published \"" + message + "\"");
    }
}

class GcpFactory implements CloudFactory {
    public FileStorage createStorage(){
        return new GcsStorage();
    }
   public MessageQueue createQueue(){
        return new PubSubQueue();
    }
    public AuditLog createAuditLog(){
        return new CloudAuditLog();
    }
}

/*
    Adding AuditLog needed a new method in the CloudFactory interface, 
    in every family's factory (AwsFactory, AzureFactory, GcpFactory), and a change in UploadService. 
    Part 2 added a new family and needed only new classes. 
    Part 3 added a new product type, so every existing factory had to change.
*/

interface AuditLog {
    void record(String entry);
}

class CloudTrailLog implements AuditLog {
    public void record(String entry) {
        System.out.println("AWS CloudTrail: recorded \"" + entry + "\"");
    }
}

class AzureMonitorLog implements AuditLog {
    public void record(String entry) {
        System.out.println("Azure Monitor: recorded \"" + entry + "\"");
    }
}

class CloudAuditLog implements AuditLog {
    public void record(String entry) {
        System.out.println("Google Cloud Audit Logs: recorded \"" + entry + "\"");
    }
}
// Bonus
class InMemoryFileStorage implements FileStorage {
    final List<String> stored = new ArrayList<>();
    public String store(String fileName) {
        stored.add(fileName);
        return "memory://uploads/" + fileName;
    }
}

class InMemoryMessageQueue implements MessageQueue {
    final List<String> published = new ArrayList<>();
    public void publish(String message) {
        published.add(message);
    }
}

class InMemoryAuditLog implements AuditLog {
    final List<String> recorded = new ArrayList<>();
    public void record(String entry) {
        recorded.add(entry);
    }
}

class InMemoryCloudFactory implements CloudFactory {
    final InMemoryFileStorage storage = new InMemoryFileStorage();
    final InMemoryMessageQueue queue = new InMemoryMessageQueue();
    final InMemoryAuditLog log = new InMemoryAuditLog();

    public FileStorage createStorage(){
        return storage;
    }
   public MessageQueue createQueue(){
        return queue;
    }
    public AuditLog createAuditLog(){
        return log;
    }
}

class UploadService {
    private final CloudFactory cloudFactory;

    public UploadService(CloudFactory cloudFactory) {
        this.cloudFactory = cloudFactory;
    }

    public void upload(String fileName) {
       String location = cloudFactory.createStorage().store(fileName);
       cloudFactory.createQueue().publish("File uploaded: " + location);
       cloudFactory.createAuditLog().record(location);
    }
}

public class Starter {
    private static void check(boolean condition, String description) {
        System.out.println((condition ? "  PASS " : "  FAIL ") + description);
    }
    
    public static void main(String[] args) {

        String provider = "AZURE";

        CloudFactory factory;

        switch (provider) {
            case "AWS":
                factory = new AwsFactory();
                    break;
            case "AZURE":
                factory = new AzureFactory();
                break;
            case "GCP":
                factory = new GcpFactory();
                    break;
            default: 
                throw new IllegalArgumentException("Unsupported cloud provider: " + provider);
        }

        UploadService uploads = new UploadService(factory);
        uploads.upload("invoice-1001.pdf");

        InMemoryCloudFactory test = new InMemoryCloudFactory();
        UploadService testUpload = new UploadService(test);
        testUpload.upload("invoice-1201.pdf");

        check(test.storage.stored.contains("invoice-1201.pdf"),"file was stored");

        check(test.queue.published.size() == 1,"exactly one message was published");

        check(test.queue.published.get(0).contains("memory://uploads/invoice-1201.pdf"),"message contains the stored location");
        
    }
}
