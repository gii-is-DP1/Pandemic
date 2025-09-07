package es.us.dp1.l3_04_24_25.pandemic.services.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

@Service
public class FileStorageService {
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
        "image/jpeg",
        "image/png",
        "image/webp",
        "image/gif",
        "image/bmp",
        "image/tiff",
        "image/svg+xml"
    );
    @Value("${file.upload-dir}")
    private String uploadDir;
    @Transactional
    public String storeFile(MultipartFile file) throws IOException {
        String mimeType = file.getContentType();
        if (!ALLOWED_MIME_TYPES.contains(mimeType)) {
            throw new IOException("Not valid file type. Only image files are allowed.");
        }

        Path copyLocation = Paths.get(uploadDir + file.getOriginalFilename());
        if (!Files.exists(copyLocation)) {
            Files.copy(file.getInputStream(), copyLocation);
        }
        return copyLocation.toString();
    }
}
