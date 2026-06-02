package br.com.maranatha.application.port.out.external.photo;

import java.util.UUID;

public interface ImportPhotosNotifierPort {
    void notifyImport(UUID albumId, String googlePhotosUrl, UUID adminId);
}
