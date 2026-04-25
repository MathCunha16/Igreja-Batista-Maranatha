package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.album.dto.CreatePhotoRequest;
import br.com.maranatha.adapter.in.web.album.dto.PhotoViewResponse;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.album.*;
import br.com.maranatha.application.port.in.album.photo.*;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Photo;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/albums")
public class AlbumController implements AlbumApi {

    private final CreateAlbumUseCase createAlbumUseCase;
    private final GetAlbumByIdUseCase getAlbumByIdUseCase;
    private final GetAllAlbumsUseCase getAllAlbumsUseCase;
    private final DeleteAlbumUseCase deleteAlbumUseCase;
    private final UpdateAlbumUseCase updateAlbumUseCase;
    private final CreatePhotoUseCase createPhotoUseCase;
    private final GetPhotoByIdUseCase getPhotoByIdUseCase;
    private final GetAllPhotosByAlbumUseCase getAllPhotosByAlbumUseCase;
    private final DeletePhotoUseCase deletePhotoUseCase;
    private final UpdatePhotoCaptionUseCase updatePhotoCaptionUseCase;
    private final AlbumWebMapper albumWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public AlbumController(CreateAlbumUseCase createAlbumUseCase, GetAlbumByIdUseCase getAlbumByIdUseCase, GetAllAlbumsUseCase getAllAlbumsUseCase, DeleteAlbumUseCase deleteAlbumUseCase, UpdateAlbumUseCase updateAlbumUseCase, CreatePhotoUseCase createPhotoUseCase, GetPhotoByIdUseCase getPhotoByIdUseCase, GetAllPhotosByAlbumUseCase getAllPhotosByAlbumUseCase, DeletePhotoUseCase deletePhotoUseCase, UpdatePhotoCaptionUseCase updatePhotoCaptionUseCase, AlbumWebMapper albumWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createAlbumUseCase = createAlbumUseCase;
        this.getAlbumByIdUseCase = getAlbumByIdUseCase;
        this.getAllAlbumsUseCase = getAllAlbumsUseCase;
        this.deleteAlbumUseCase = deleteAlbumUseCase;
        this.updateAlbumUseCase = updateAlbumUseCase;
        this.createPhotoUseCase = createPhotoUseCase;
        this.getPhotoByIdUseCase = getPhotoByIdUseCase;
        this.getAllPhotosByAlbumUseCase = getAllPhotosByAlbumUseCase;
        this.deletePhotoUseCase = deletePhotoUseCase;
        this.updatePhotoCaptionUseCase = updatePhotoCaptionUseCase;
        this.albumWebMapper = albumWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @Override
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<AlbumViewResponse> create(
            @RequestPart("request") @Valid CreateAlbumRequest request,
            @RequestPart("file") MultipartFile file
    ) {
        CreateAlbumCommand command = albumWebMapper.toCommand(request, file);
        Album album = createAlbumUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(album.getId());
        return ResponseEntity.created(location).body(albumWebMapper.toResponse(album));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AlbumViewResponse> getById(@PathVariable UUID id) {
        Album album = getAlbumByIdUseCase.execute(id);
        return ResponseEntity.ok(albumWebMapper.toResponse(album));
    }

    @Override
    @GetMapping
    public ResponseEntity<Page<AlbumViewResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<Album> albums = getAllAlbumsUseCase.execute(page, size);
        return ResponseEntity.ok(albums.map(albumWebMapper::toResponse));
    }

    @Override
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<AlbumViewResponse> update(
            @PathVariable UUID id,
            @RequestPart("request") @Valid CreateAlbumRequest request,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        CreateAlbumCommand command = albumWebMapper.toCommand(request, file);
        Album album = updateAlbumUseCase.execute(id, command);
        return ResponseEntity.ok(albumWebMapper.toResponse(album));
    }

    @Override
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        deleteAlbumUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{albumId}/photos")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<PhotoViewResponse> addPhoto(
            @PathVariable UUID albumId,
            @RequestPart(value = "request", required = false) @Valid CreatePhotoRequest request,
            @RequestPart(value = "file", required = true) MultipartFile file
    ) {
        CreatePhotoCommand command = albumWebMapper.toPhotoCommand(albumId, request, file);
        Photo photo = createPhotoUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(photo.getId());
        return ResponseEntity.created(location).body(albumWebMapper.toPhotoResponse(photo));
    }

    @GetMapping("/photos/{photoId}")
    public ResponseEntity<PhotoViewResponse> getPhotoById(
            @PathVariable UUID photoId
    ){
        Photo photo = getPhotoByIdUseCase.execute(photoId);
        return ResponseEntity.ok(albumWebMapper.toPhotoResponse(photo));
    }

    @GetMapping("/{albumId}/photos")
    public ResponseEntity<Page<PhotoViewResponse>> getAllPhotosByAlbum(
            @PathVariable UUID albumId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ){
        Page<Photo> photos = getAllPhotosByAlbumUseCase.execute(albumId, page, size);
        return ResponseEntity.ok(photos.map(albumWebMapper::toPhotoResponse));
    }

    @DeleteMapping("/photos/{photoId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deletePhoto(
            @PathVariable UUID photoId
    ){
        deletePhotoUseCase.execute(photoId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/photos/{photoId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<PhotoViewResponse> updatePhotoCaption(
            @PathVariable UUID photoId,
            @RequestBody @Valid CreatePhotoRequest updateRequest
    ){
        Photo photo = updatePhotoCaptionUseCase.execute(photoId, updateRequest.caption()); // Bug aqui <--
        return ResponseEntity.ok(albumWebMapper.toPhotoResponse(photo));
    }

}