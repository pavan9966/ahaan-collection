package com.ahaancollection.integration;

import com.ahaancollection.config.AppProperties;
import com.ahaancollection.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Handles product/review media uploads with automatic resizing for images (FR-13.4).
 * Uses local filesystem in dev/sandbox; swap with S3/Cloudinary in production.
 */
@Service
public class MediaStorageService {

    private final AppProperties props;

    public MediaStorageService(AppProperties props) {
        this.props = props;
    }

    public String storeMedia(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Uploaded file is empty.");
        }
        try {
            String safeFolder = (folder == null || folder.isBlank())
                    ? "misc"
                    : folder.trim().replaceAll("[^a-zA-Z0-9_-]", "");
            if (safeFolder.isBlank()) {
                safeFolder = "misc";
            }
            Path dir = Paths.get(props.getIntegrations().getStorage().getUploadDir(), safeFolder).toAbsolutePath().normalize();
            Files.createDirectories(dir);

            String original = file.getOriginalFilename() == null ? "asset" : file.getOriginalFilename();
            String rawExt = original.contains(".") ? original.substring(original.lastIndexOf('.')).toLowerCase() : ".jpg";
            String ext = rawExt.replaceAll("[^a-z0-9.]", "");
            if (ext.isBlank() || ".".equals(ext)) {
                ext = ".jpg";
            }
            String baseId = UUID.randomUUID().toString().substring(0, 12);
            String baseUrl = props.getIntegrations().getStorage().getCdnBaseUrl().replaceAll("/+$", "");

            String contentType = file.getContentType();
            if (contentType != null && contentType.startsWith("image/") && !ext.equals(".svg")) {
                BufferedImage input = ImageIO.read(file.getInputStream());
                if (input != null && input.getWidth() > 1400) {
                    int newWidth = 1400;
                    int newHeight = (int) ((double) input.getHeight() * newWidth / input.getWidth());
                    BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = resized.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    g.drawImage(input, 0, 0, newWidth, newHeight, null);
                    g.dispose();
                    String jpgFilename = baseId + ".jpg";
                    ImageIO.write(resized, "jpg", dir.resolve(jpgFilename).toFile());
                    return baseUrl + "/" + safeFolder + "/" + jpgFilename;
                }
            }

            String filename = baseId + ext;
            Path target = dir.resolve(filename);
            Files.copy(file.getInputStream(), target);
            return baseUrl + "/" + safeFolder + "/" + filename;
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store media: " + e.getMessage());
        }
    }
}
