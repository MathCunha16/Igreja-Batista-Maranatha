package br.com.maranatha.application.utils;

import br.com.maranatha.application.port.out.storage.FileStoragePort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileStorageUtilTest {

    @Mock
    private FileStoragePort fileStoragePort;

    @InjectMocks
    private FileStorageUtil fileStorageUtil;

    @Test
    @DisplayName("Should generate key using extension from original filename when valid")
    void shouldGenerateKeyFromOriginalFilename() {
        // ARRANGE
        String folder = "users";
        String originalName = "profile-pic.JPG"; // Uppercase test
        String contentType = "image/jpeg";

        // ACT
        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        // ASSERT
        assertNotNull(result);
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".jpg")); // Should be lowercased

        // Ensure UUID is present (length of folder + / + uuid + .ext)
        // UUID is 36 chars. "users/" is 6. ".jpg" is 4. Total ~46
        assertTrue(result.length() > 40);
    }

    @Test
    @DisplayName("Should fallback to content-type extension when filename has no extension")
    void shouldFallbackToContentTypeWhenNameHasNoExtension() {
        // ARRANGE
        String folder = "notices";
        String originalName = "my-file";
        String contentType = "image/png";

        // ACT
        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        // ASSERT
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".png"));
    }

    @Test
    @DisplayName("Should fallback to content-type extension when filename extension is invalid/unknown")
    void shouldFallbackToContentTypeWhenExtensionUnknown() {
        // ARRANGE
        String folder = "notices";
        String originalName = "malicious.exe"; // Invalid extension
        String contentType = "image/jpeg";     // Valid content type

        // ACT
        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        // ASSERT
        // Logic: Step 1 fails (exe not allowed), Step 2 picks up jpeg
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".jpg"));
        assertFalse(result.endsWith(".exe")); // Sanitization check
    }

    @Test
    @DisplayName("Should generate key with no extension if both name and content-type are unknown")
    void shouldGenerateKeyWithNoExtensionIfUnknown() {
        // ARRANGE
        String folder = "misc";
        String originalName = "file";
        String contentType = "application/octet-stream";

        // ACT
        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        // ASSERT
        assertTrue(result.startsWith(folder + "/"));
        assertFalse(result.contains(".")); // No extension added
    }

    @Test
    @DisplayName("Should handle null original name gracefully")
    void shouldHandleNullOriginalName() {
        // ARRANGE
        String folder = "temp";
        String contentType = "image/png";

        // ACT
        String result = fileStorageUtil.generateUniqueFileKey(folder, null, contentType);

        // ASSERT
        assertTrue(result.endsWith(".png"));
    }

    @Test
    @DisplayName("Should return TRUE for valid extension and valid content type")
    void shouldAllowValidImage() {
        assertTrue(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg"));
        assertTrue(fileStorageUtil.isAllowedImage("image.png", "image/png"));
        assertTrue(fileStorageUtil.isAllowedImage("pic.JPEG", "image/jpeg")); // Case insensitive
    }

    @Test
    @DisplayName("Should return FALSE for invalid content type regardless of extension")
    void shouldBlockInvalidContentType() {
        // Even if name is .jpg, if the browser says it's a PDF, we block it (logic relies heavily on contentTypeValid)
        assertFalse(fileStorageUtil.isAllowedImage("photo.jpg", "application/pdf"));
        assertFalse(fileStorageUtil.isAllowedImage("photo.png", "text/plain"));
    }

    @Test
    @DisplayName("Should return TRUE if content type is valid even if extension is weird (Content-Type trust)")
    void shouldTrustContentTypeWhenExtensionIsWeird() {
        assertTrue(fileStorageUtil.isAllowedImage("script.sh", "image/jpeg"));
    }

    @Test
    @DisplayName("Should return FALSE for null content type")
    void shouldBlockNullContentType() {
        assertFalse(fileStorageUtil.isAllowedImage("photo.jpg", null));
    }

    @Test
    @DisplayName("Should call delete on storage port when key is valid")
    void shouldCallDeleteSuccessfully() {
        // ARRANGE
        String fileKey = "users/123/photo.jpg";

        // ACT
        fileStorageUtil.deleteSilently(fileStoragePort, fileKey);

        // ASSERT
        verify(fileStoragePort, times(1)).delete(fileKey);
    }

    @Test
    @DisplayName("Should catch exception and log warning (not throw) when delete fails")
    void shouldCatchExceptionLogAndNotThrow() {
        // ARRANGE
        String fileKey = "users/123/broken.jpg";
        doThrow(new RuntimeException("S3 connection failed")).when(fileStoragePort).delete(fileKey);

        // ACT & ASSERT
        assertDoesNotThrow(() -> fileStorageUtil.deleteSilently(fileStoragePort, fileKey));

        verify(fileStoragePort, times(1)).delete(fileKey);
    }

    @Test
    @DisplayName("Should do nothing when file key is null or blank")
    void shouldDoNothingWhenKeyIsInvalid() {
        // ACT
        fileStorageUtil.deleteSilently(fileStoragePort, null);
        fileStorageUtil.deleteSilently(fileStoragePort, "");
        fileStorageUtil.deleteSilently(fileStoragePort, "   ");

        // ASSERT
        verifyNoInteractions(fileStoragePort);
    }
}