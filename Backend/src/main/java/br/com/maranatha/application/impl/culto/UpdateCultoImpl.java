package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.InvalidYouTubeUrlException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.UpdateCultoCommand;
import br.com.maranatha.application.port.in.culto.UpdateCultoUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.YouTubeIdExtractorUtil;
import br.com.maranatha.domain.model.Culto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

public class UpdateCultoImpl implements UpdateCultoUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final SongRepositoryPort songRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private static final String YOUTUBE_THUMBNAIL_PREFIX = "https://img.youtube.com/vi/";
    private static final Logger logger = LoggerFactory.getLogger(UpdateCultoImpl.class);

    public UpdateCultoImpl(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.songRepositoryPort = songRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Culto execute(UpdateCultoCommand command) {
        Culto culto = cultoRepositoryPort.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("Culto", command.id()));

        String oldFileKey = extractUploadedFileKey(culto.getThumbnailUrl());

        String newThumbnailUrl = culto.getThumbnailUrl();
        String newYoutubeId = culto.getYoutubeVideoId();
        boolean hasNewPhoto = command.photoInputStream() != null;
        boolean hasNewYoutube = command.youtubeVideoUrl() != null && !command.youtubeVideoUrl().isBlank();

        if (!hasNewPhoto && !hasNewYoutube && culto.getThumbnailUrl() == null) {
            throw new BusinessRuleException("Culto has no thumbnail. Either a photo or a YouTube URL must be provided.");
        }

        String newFileKey = null;

        // --- Process YouTube ---
        if (hasNewYoutube) {
            String extractedId = YouTubeIdExtractorUtil.extract(command.youtubeVideoUrl());
            if (extractedId == null) {
                throw new InvalidYouTubeUrlException("Invalid YouTube URL or video id.");
            }
            newYoutubeId = extractedId;
            newThumbnailUrl = "https://img.youtube.com/vi/" + extractedId + "/hqdefault.jpg";
        }

        // --- Process photo upload ---
        if (hasNewPhoto) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            newFileKey = fileStorageUtil.generateUniqueFileKey("cultos", command.fileName(), command.contentType());
            fileStoragePort.upload(newFileKey, command.photoInputStream(), command.contentType());
            newThumbnailUrl = fileStorageUtil.buildPublicUrl(newFileKey);
        }

        // --- Update fields ---
        updateCultoFields(culto, command, newThumbnailUrl, newYoutubeId);

        culto.setUpdatedAt(LocalDateTime.now());

        try {
            Culto savedCulto = cultoRepositoryPort.save(culto);

            if (newFileKey != null && oldFileKey != null && !oldFileKey.equals(newFileKey)) {
                fileStorageUtil.deleteSilently(fileStoragePort, oldFileKey);
            }

            return savedCulto;

        } catch (Exception dbException) {
            if (newFileKey != null) {
                logger.error("Error updating culto in DB. Compensating: deleting NEW file '{}'.", newFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, newFileKey);
            }
            throw dbException;
        }
    }

    private void updateCultoFields(Culto culto, UpdateCultoCommand command, String newThumbnailUrl, String newYoutubeId) {
        if (command.title() != null) culto.setTitle(command.title());
        if (command.date() != null) culto.setDate(command.date());
        if (command.description() != null) culto.setDescription(command.description());
        if (command.preacherName() != null) culto.setPreacherName(command.preacherName());
        if (command.documentUrl() != null) culto.setDocumentUrl(command.documentUrl());

        culto.setThumbnailUrl(newThumbnailUrl);
        culto.setYoutubeVideoId(newYoutubeId);

        if (command.setList() != null) {
            java.util.List<br.com.maranatha.domain.model.CultoSetlistItem> newItems = command.setList().stream()
                    .map(item -> {
                        if (!songRepositoryPort.existsById(item.songId())) {
                            throw new br.com.maranatha.application.exception.ResourceNotFoundException("Song", item.songId());
                        }
                        return new br.com.maranatha.domain.model.CultoSetlistItem(culto.getId(), item.songId(), item.position());
                    })
                    .toList();
            
            culto.updateSetlist(newItems);
        }
    }

    private String extractUploadedFileKey(String thumbnailUrl) {
        if (thumbnailUrl == null) return null;
        if (thumbnailUrl.startsWith(YOUTUBE_THUMBNAIL_PREFIX)) return null;
        return fileStorageUtil.extractFileKeyFromUrl(thumbnailUrl);
    }
}
