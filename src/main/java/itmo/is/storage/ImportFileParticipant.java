package itmo.is.storage;

import jakarta.transaction.RollbackException;
import jakarta.transaction.SystemException;
import jakarta.transaction.TransactionManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.transaction.xa.XAResource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class ImportFileParticipant {
    private final ImportFileStorage storage;
    private final TransactionManager transactionManager;
    private final Path journal;

    public ImportFileParticipant(ImportFileStorage storage, TransactionManager transactionManager,
                                 @Value("${import.jta.directory:${catalina.base}/lab3-jta}") String directory)
            throws IOException {
        this.storage = storage;
        this.transactionManager = transactionManager;
        journal = Files.createDirectories(Path.of(directory).toAbsolutePath().resolve("files"));
    }

    public String upload(byte[] bytes) {
        FileXaResource resource = new FileXaResource(storage, journal);
        try {
            if (!transactionManager.getTransaction().enlistResource(resource)) {
                throw new IllegalStateException("Не удалось подключить S3 к транзакции");
            }
        } catch (RollbackException | SystemException e) {
            throw new IllegalStateException("Не удалось подключить S3 к транзакции", e);
        }
        return resource.upload(bytes);
    }

    public XAResource recoveryResource() {
        return new FileXaResource(storage, journal);
    }
}
