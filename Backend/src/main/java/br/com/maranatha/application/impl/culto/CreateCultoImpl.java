package br.com.maranatha.application.impl.culto;

import br.com.maranatha.application.exception.BusinessRuleException;
import br.com.maranatha.application.exception.InvalidImageException;
import br.com.maranatha.application.exception.InvalidYouTubeUrlException;
import br.com.maranatha.application.exception.ResourceNotFoundException;
import br.com.maranatha.application.port.in.culto.CreateCultoCommand;
import br.com.maranatha.application.port.in.culto.CreateCultoUseCase;
import br.com.maranatha.application.port.out.persistence.CultoRepositoryPort;
import br.com.maranatha.application.port.out.persistence.SongRepositoryPort;
import br.com.maranatha.application.port.out.storage.FileStoragePort;
import br.com.maranatha.application.utils.FileStorageUtil;
import br.com.maranatha.application.utils.YouTubeIdExtractorUtil;
import br.com.maranatha.domain.model.Culto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class CreateCultoImpl implements CreateCultoUseCase {

    private final CultoRepositoryPort cultoRepositoryPort;
    private final SongRepositoryPort songRepositoryPort;
    private final FileStoragePort fileStoragePort;
    private final FileStorageUtil fileStorageUtil;

    private static final Logger logger = LoggerFactory.getLogger(CreateCultoImpl.class);

    public CreateCultoImpl(CultoRepositoryPort cultoRepositoryPort, SongRepositoryPort songRepositoryPort, FileStoragePort fileStoragePort, FileStorageUtil fileStorageUtil) {
        this.cultoRepositoryPort = cultoRepositoryPort;
        this.songRepositoryPort = songRepositoryPort;
        this.fileStoragePort = fileStoragePort;
        this.fileStorageUtil = fileStorageUtil;
    }

    @Override
    public Culto execute(CreateCultoCommand command) {

        boolean hasPhoto = command.photoInputStream() != null;
        boolean hasYoutube = command.youtubeVideoUrl() != null && !command.youtubeVideoUrl().isBlank();

        if (!hasPhoto && !hasYoutube) {
            throw new BusinessRuleException("Either a photo or a YouTube URL must be provided.");
        }

        String finalThumbnailUrl;
        String uploadedFileKey = null;

        String youtubeVideoId = null;
        if (hasYoutube) {
            youtubeVideoId = YouTubeIdExtractorUtil.extract(command.youtubeVideoUrl());
            if (youtubeVideoId == null) {
                throw new InvalidYouTubeUrlException("Invalid YouTube URL or video id.");
            }
        }

        if (command.photoInputStream() != null) {
            if (!fileStorageUtil.isAllowedImage(command.fileName(), command.contentType())) {
                throw new InvalidImageException("Invalid file type. Only images are allowed.");
            }

            uploadedFileKey = fileStorageUtil.generateUniqueFileKey("cultos", command.fileName(), command.contentType());
            fileStoragePort.upload(uploadedFileKey, command.photoInputStream(), command.contentType());
            finalThumbnailUrl = fileStorageUtil.buildPublicUrl(uploadedFileKey);

        } else {
            finalThumbnailUrl = "https://img.youtube.com/vi/" + youtubeVideoId + "/hqdefault.jpg";
        }

        Culto culto = new Culto(
                UUID.randomUUID(),
                command.title(),
                command.date(),
                command.description(),
                command.preacherName(),
                command.documentUrl(),
                youtubeVideoId,
                finalThumbnailUrl,
                new ArrayList<>()
        );

        culto.setCreatedAt(LocalDateTime.now());

        if (command.setList() != null) {
            command.setList().forEach(item -> {
                if (!songRepositoryPort.existsById(item.songId())) {
                    throw new ResourceNotFoundException("Song", item.songId());
                }
                culto.addSong(item.songId(), item.position());
            });
        }

        try {
            return cultoRepositoryPort.save(culto);
        } catch (Exception dbException) {
            if (uploadedFileKey != null) {
                logger.error("Error trying to save Culto on database, initializing compensation: deleting file '{}'.", uploadedFileKey);
                fileStorageUtil.deleteSilently(fileStoragePort, uploadedFileKey);
            }
            throw dbException;
        }
    }
}