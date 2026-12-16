package forum.dao.services;

import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.GetObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import forum.config.MinioProperties;

import java.io.InputStream;
import java.util.UUID;

@Service
public class ImageService {

    private final MinioClient minioClient;
    private final String bucketName;

    public ImageService(MinioClient minioClient, MinioProperties minioProperties) {
        this.minioClient = minioClient;
        this.bucketName = minioProperties.getBucketName();
    }

    public String uploadImage(MultipartFile file, String objectName) throws Exception {
        String key = objectName != null ? objectName : UUID.randomUUID().toString() + "_" + file.getOriginalFilename();

        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(key)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );
        }

        return key;
    }

    public boolean objectExists(String objectName) throws Exception {
        try {
            minioClient.statObject(
                io.minio.StatObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .build()
            );
            return true;
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("NoSuchKey")) {
                return false;
            }
            throw e;
        }
    }

    public String getImageUrl(String objectName) {
        try {
            return minioClient.getPresignedObjectUrl(
                io.minio.GetPresignedObjectUrlArgs.builder()
                    .method(io.minio.http.Method.GET)
                    .bucket(bucketName)
                    .object(objectName)
                    .expiry(7 * 24 * 60 * 60)  // 7 days
                    .build()
            );
        } catch (Exception e) {
            return "/images/default.png";
        }
    }
}
