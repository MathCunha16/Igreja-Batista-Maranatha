package br.com.maranatha.application.utils;

import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.infrastructure.configuration.properties.StorageProperties;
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

    @Mock
    private StorageProperties storageProperties;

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
        assertTrue(result.length() > 40);
    }

    @Test
    @DisplayName("Should generate key using .jpeg when original filename is .jpeg")
    void shouldGenerateKeyFromOriginalFilenameJpegExtension() {
        String folder = "users";
        String originalName = "photo.JPEG";
        String contentType = "image/jpeg";

        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        assertNotNull(result);
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".jpeg"));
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
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".jpg"));
        assertFalse(result.endsWith(".exe"));
    }

    @Test
    @DisplayName("Should generate key with no extension if both name extension is invalid and content-type is null")
    void shouldGenerateKeyWithNoExtensionIfInvalidExtensionAndNullContentType() {
        String folder = "misc";
        String originalName = "evil.exe";
        String contentType = null;

        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        assertTrue(result.startsWith(folder + "/"));
        assertFalse(result.contains(".")); // do not add extension
    }

    @Test
    @DisplayName("Should generate key with no extension if original name and content-type are null")
    void shouldGenerateKeyWithNoExtensionIfNameAndContentTypeNull() {
        String folder = "misc";

        String result = fileStorageUtil.generateUniqueFileKey(folder, null, null);

        assertTrue(result.startsWith(folder + "/"));
        assertFalse(result.contains(".")); // without extension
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
    @DisplayName("Should generate key using .webp when original filename is .webp")
    void shouldGenerateKeyFromOriginalFilenameWebpExtension() {
        String folder = "users";
        String originalName = "photo.WEBP";
        String contentType = "image/webp";

        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        assertNotNull(result);
        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".webp"));
    }

    @Test
    @DisplayName("Should fallback to webp extension when content-type is image/webp and filename has no extension")
    void shouldFallbackToContentTypeWebpWhenNameHasNoExtension() {
        String folder = "notices";
        String originalName = "my-file";
        String contentType = "image/webp";

        String result = fileStorageUtil.generateUniqueFileKey(folder, originalName, contentType);

        assertTrue(result.startsWith(folder + "/"));
        assertTrue(result.endsWith(".webp"));
    }

    // -----------------------
    // buildPublicUrl TESTS
    // -----------------------

    @Test
    @DisplayName("buildPublicUrl should return null when fileKey is null/blank")
    void buildPublicUrlShouldReturnNullForInvalidFileKey() {
        assertNull(fileStorageUtil.buildPublicUrl(null));
        assertNull(fileStorageUtil.buildPublicUrl(""));
        assertNull(fileStorageUtil.buildPublicUrl("   "));

        verifyNoInteractions(storageProperties);
    }

    @Test
    @DisplayName("buildPublicUrl should return null when endpoint (publicUrl) is null")
    void buildPublicUrlShouldReturnNullWhenEndpointIsNull() {
        when(storageProperties.getPublicUrl()).thenReturn(null);

        String result = fileStorageUtil.buildPublicUrl("users/abc.jpg");

        assertNull(result);
        verify(storageProperties, times(1)).getPublicUrl();
        verify(storageProperties, never()).getBucketName();
    }

    @Test
    @DisplayName("buildPublicUrl should trim trailing slashes and build final url")
    void buildPublicUrlShouldTrimTrailingSlashesAndBuildUrl() {
        when(storageProperties.getPublicUrl()).thenReturn("https://minio-host///");
        when(storageProperties.getBucketName()).thenReturn("bucket-name");

        String result = fileStorageUtil.buildPublicUrl("folder/file.jpg");

        assertEquals("https://minio-host/bucket-name/folder/file.jpg", result);
        verify(storageProperties).getPublicUrl();
        verify(storageProperties).getBucketName();
    }

    @Test
    @DisplayName("buildPublicUrl should not change endpoint when it has no trailing slash")
    void buildPublicUrlShouldNotChangeEndpointWithoutTrailingSlash() {
        when(storageProperties.getPublicUrl()).thenReturn("https://minio-host");
        when(storageProperties.getBucketName()).thenReturn("bucket-name");

        String result = fileStorageUtil.buildPublicUrl("folder/file.jpg");

        assertEquals("https://minio-host/bucket-name/folder/file.jpg", result);
    }

    // -----------------------
    // isAllowedImage TESTS
    // -----------------------

    @Test
    @DisplayName("Should return TRUE for valid extension and valid content type")
    void shouldAllowValidImage() {
        assertTrue(fileStorageUtil.isAllowedImage("photo.jpg", "image/jpeg"));
        assertTrue(fileStorageUtil.isAllowedImage("image.png", "image/png"));
        assertTrue(fileStorageUtil.isAllowedImage("pic.JPEG", "image/jpeg"));
        assertTrue(fileStorageUtil.isAllowedImage("photo.webp", "image/webp"));
    }

    @Test
    @DisplayName("Should return TRUE when filename has no extension but content-type is valid")
    void shouldAllowWhenNoExtensionButValidContentType() {
        assertTrue(fileStorageUtil.isAllowedImage("file", "image/png"));
        assertTrue(fileStorageUtil.isAllowedImage("file", "image/jpeg"));
        assertTrue(fileStorageUtil.isAllowedImage("file", "image/webp"));
    }

    @Test
    @DisplayName("Should return FALSE for invalid content type regardless of extension")
    void shouldBlockInvalidContentType() {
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

    // -----------------------
    // deleteSilently TESTS
    // -----------------------

    @Test
    @DisplayName("Should call delete on storage port when key is valid")
    void shouldCallDeleteSuccessfully() {
        String fileKey = "users/123/photo.jpg";

        fileStorageUtil.deleteSilently(fileStoragePort, fileKey);

        verify(fileStoragePort, times(1)).delete(fileKey);
    }

    @Test
    @DisplayName("Should catch exception and log warning (not throw) when delete fails")
    void shouldCatchExceptionLogAndNotThrow() {
        String fileKey = "users/123/broken.jpg";
        doThrow(new RuntimeException("S3 connection failed")).when(fileStoragePort).delete(fileKey);

        assertDoesNotThrow(() -> fileStorageUtil.deleteSilently(fileStoragePort, fileKey));
        verify(fileStoragePort, times(1)).delete(fileKey);
    }

    @Test
    @DisplayName("Should do nothing when file key is null or blank")
    void shouldDoNothingWhenKeyIsInvalid() {
        fileStorageUtil.deleteSilently(fileStoragePort, null);
        fileStorageUtil.deleteSilently(fileStoragePort, "");
        fileStorageUtil.deleteSilently(fileStoragePort, "   ");

        verifyNoInteractions(fileStoragePort);
    }

    // -----------------------
    // extractFileKeyFromUrl TESTS
    // -----------------------

    @Test
    @DisplayName("extractFileKeyFromUrl should return null when url is null/blank")
    void extractFileKeyFromUrlShouldReturnNullForInvalidUrl() {
        assertNull(fileStorageUtil.extractFileKeyFromUrl(null));
        assertNull(fileStorageUtil.extractFileKeyFromUrl(""));
        assertNull(fileStorageUtil.extractFileKeyFromUrl("   "));

        verifyNoInteractions(storageProperties);
    }

    @Test
    @DisplayName("extractFileKeyFromUrl should strip endpoint and bucket prefix from url")
    void extractFileKeyFromUrlShouldStripEndpointAndBucket() {
        when(storageProperties.getPublicUrl()).thenReturn("http://localhost:9000");
        when(storageProperties.getBucketName()).thenReturn("maranatha-storage");

        String result = fileStorageUtil.extractFileKeyFromUrl(
                "http://localhost:9000/maranatha-storage/cultos/abc123.jpg");

        assertEquals("cultos/abc123.jpg", result);
    }

    @Test
    @DisplayName("extractFileKeyFromUrl should handle endpoint with trailing slash")
    void extractFileKeyFromUrlShouldHandleEndpointWithTrailingSlash() {
        when(storageProperties.getPublicUrl()).thenReturn("http://localhost:9000/");
        when(storageProperties.getBucketName()).thenReturn("my-bucket");

        String result = fileStorageUtil.extractFileKeyFromUrl(
                "http://localhost:9000/my-bucket/notices/banner.png");

        assertEquals("notices/banner.png", result);
    }

    @Test
    @DisplayName("extractFileKeyFromUrl should handle endpoint without bucket prefix")
    void extractFileKeyFromUrlShouldHandleUrlWithoutBucketPrefix() {
        when(storageProperties.getPublicUrl()).thenReturn("http://localhost:9000");
        when(storageProperties.getBucketName()).thenReturn("bucket");

        String result = fileStorageUtil.extractFileKeyFromUrl(
                "http://localhost:9000/bucket/folder/file.png");

        assertEquals("folder/file.png", result);
    }

    @Test
    @DisplayName("extractFileKeyFromUrl should return url as-is when endpoint is null")
    void extractFileKeyFromUrlShouldReturnUrlAsIsWhenEndpointNull() {
        when(storageProperties.getPublicUrl()).thenReturn(null);

        String result = fileStorageUtil.extractFileKeyFromUrl("cultos/orphan.jpg");

        assertEquals("cultos/orphan.jpg", result);
    }
}