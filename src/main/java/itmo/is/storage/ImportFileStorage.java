package itmo.is.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;
import java.time.Duration;

@Component
public class ImportFileStorage implements AutoCloseable {
    private static final String BUCKET = "organization-imports";
    private final S3Client s3;

    public ImportFileStorage(@Value("${import.s3.endpoint:http://127.0.0.1:8333}") String endpoint,
                             @Value("${import.s3.access-key:lab3}") String accessKey,
                             @Value("${import.s3.secret-key:lab3-local-secret}") String secretKey) {
        s3 = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .forcePathStyle(true)
                .region(Region.US_EAST_1)
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .overrideConfiguration(config -> config.apiCallTimeout(Duration.ofSeconds(8))
                        .apiCallAttemptTimeout(Duration.ofSeconds(4)))
                .build();
    }

    void put(String key, byte[] bytes) {
        try {
            s3.putObject(request -> request.bucket(BUCKET).key(key), RequestBody.fromBytes(bytes));
        } catch (SdkException e) {
            throw new StorageUnavailableException(e);
        }
    }

    void delete(String key) {
        s3.deleteObject(request -> request.bucket(BUCKET).key(key));
    }

    public byte[] download(String key) {
        try {
            return s3.getObjectAsBytes(request -> request.bucket(BUCKET).key(key)).asByteArray();
        } catch (SdkException e) {
            throw new StorageUnavailableException(e);
        }
    }

    @Override
    public void close() {
        s3.close();
    }

    public static class StorageUnavailableException extends RuntimeException {
        public StorageUnavailableException(Throwable cause) {
            super("Хранилище файлов временно недоступно.", cause);
        }
    }
}
