package br.com.maranatha.domain.model;

import br.com.maranatha.application.exception.ResourceAlreadyExistsException;
import br.com.maranatha.domain.model.base.BaseEntity;

import java.time.LocalDateTime;
import java.util.*;

public class Culto extends BaseEntity {

    private UUID id;
    private String title;
    private LocalDateTime date;
    private String description;
    private String preacherName;
    private String documentUrl;
    private String youtubeVideoId;
    private String thumbnailUrl;
    private List<CultoSetlistItem> setList;

    public Culto() {
        // Empty constructor
    }

    public Culto(UUID id, String title, LocalDateTime date, String description, String preacherName, String documentUrl, String youtubeVideoId, String thumbnailUrl, List<CultoSetlistItem> setList) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.description = description;
        this.preacherName = preacherName;
        this.documentUrl = documentUrl;
        this.youtubeVideoId = youtubeVideoId;
        this.thumbnailUrl = thumbnailUrl;
        this.setList = setList;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPreacherName() {
        return preacherName;
    }

    public void setPreacherName(String preacherName) {
        this.preacherName = preacherName;
    }

    public String getDocumentUrl() {
        return documentUrl;
    }

    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }

    public String getYoutubeVideoId() {
        return youtubeVideoId;
    }

    public void setYoutubeVideoId(String youtubeVideoId) {
        this.youtubeVideoId = youtubeVideoId;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl;
    }

    public List<CultoSetlistItem> getSetList() {
        return setList;
    }

    public void setSetList(List<CultoSetlistItem> setList) {
        this.setList = setList;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Culto culto = (Culto) o;
        return Objects.equals(id, culto.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public void addSong(UUID songId, int position) {
        if (this.setList == null) {
            this.setList = new ArrayList<>();
        }

        boolean alreadyInSetlist = this.setList.stream()
                .anyMatch(item -> item.getSongId().equals(songId));

        if (alreadyInSetlist) {
            throw new ResourceAlreadyExistsException("Song", "songId", songId);
        }

        // Shift positions if the new position is already occupied
        this.setList.stream()
                .filter(item -> item.getPosition() >= position)
                .forEach(item -> item.setPosition(item.getPosition() + 1));

        CultoSetlistItem item = new CultoSetlistItem(this.id, songId, position);
        this.setList.add(item);
    }

    public void updateSetlist(List<CultoSetlistItem> newItems) {
        if (this.setList == null) {
            this.setList = new ArrayList<>();
        }

        if (newItems == null || newItems.isEmpty()) {
            this.setList.clear();
            return;
        }

        // Remove items not present in the new list
        Set<UUID> newSongIds = new java.util.HashSet<>(newItems.stream()
                .map(CultoSetlistItem::getSongId)
                .toList());
        
        this.setList.removeIf(item -> !newSongIds.contains(item.getSongId()));

        // Update existing items or add new ones
        for (CultoSetlistItem newItem : newItems) {
            Optional<CultoSetlistItem> existingItem = this.setList.stream()
                    .filter(item -> item.getSongId().equals(newItem.getSongId()))
                    .findFirst();

            if (existingItem.isPresent()) {
                existingItem.get().setPosition(newItem.getPosition());
            } else {
                this.setList.add(new CultoSetlistItem(this.id, newItem.getSongId(), newItem.getPosition()));
            }
        }
    }

    public void removeSong(UUID songId) {
        if (this.setList == null || this.setList.isEmpty()) {
            return;
        }

        Optional<CultoSetlistItem> itemToRemove = this.setList.stream()
                .filter(item -> item.getSongId().equals(songId))
                .findFirst();

        if (itemToRemove.isPresent()) {
            int removedPosition = itemToRemove.get().getPosition();
            this.setList.remove(itemToRemove.get());

            // Shift positions down (decrementing positions higher than the removed one)
            this.setList.stream()
                    .filter(item -> item.getPosition() > removedPosition)
                    .forEach(item -> item.setPosition(item.getPosition() - 1));
        }
    }

    public List<CultoSetlistItem> getOrderedSetlist() {
        if (this.setList == null) return new ArrayList<>();
        return this.setList.stream()
                .sorted(Comparator.comparingInt(CultoSetlistItem::getPosition))
                .toList();
    }
}
