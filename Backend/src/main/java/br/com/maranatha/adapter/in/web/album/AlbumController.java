package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.*;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.album.*;
import br.com.maranatha.application.port.in.album.photo.*;
import br.com.maranatha.domain.model.Album;
import br.com.maranatha.domain.model.Photo;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
    private final ImportGooglePhotosUseCase importGooglePhotosUseCase;
    private final ProcessImportCallbackUseCase processImportCallbackUseCase;
    private final AlbumWebMapper albumWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public AlbumController(CreateAlbumUseCase createAlbumUseCase, GetAlbumByIdUseCase getAlbumByIdUseCase, GetAllAlbumsUseCase getAllAlbumsUseCase, DeleteAlbumUseCase deleteAlbumUseCase, UpdateAlbumUseCase updateAlbumUseCase, CreatePhotoUseCase createPhotoUseCase, GetPhotoByIdUseCase getPhotoByIdUseCase, GetAllPhotosByAlbumUseCase getAllPhotosByAlbumUseCase, DeletePhotoUseCase deletePhotoUseCase, UpdatePhotoCaptionUseCase updatePhotoCaptionUseCase, ImportGooglePhotosUseCase importGooglePhotosUseCase, ProcessImportCallbackUseCase processImportCallbackUseCase, AlbumWebMapper albumWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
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
        this.importGooglePhotosUseCase = importGooglePhotosUseCase;
        this.processImportCallbackUseCase = processImportCallbackUseCase;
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
            @RequestPart("request") CreateAlbumRequest request,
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

    @Override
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

    @Override
    @GetMapping("/photos/{photoId}")
    public ResponseEntity<PhotoViewResponse> getPhotoById(
            @PathVariable UUID photoId
    ){
        Photo photo = getPhotoByIdUseCase.execute(photoId);
        return ResponseEntity.ok(albumWebMapper.toPhotoResponse(photo));
    }

    @Override
    @GetMapping("/{albumId}/photos")
    public ResponseEntity<Page<PhotoViewResponse>> getAllPhotosByAlbum(
            @PathVariable UUID albumId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ){
        Page<Photo> photos = getAllPhotosByAlbumUseCase.execute(albumId, page, size);
        return ResponseEntity.ok(photos.map(albumWebMapper::toPhotoResponse));
    }

    @Override
    @DeleteMapping("/photos/{photoId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> deletePhoto(
            @PathVariable UUID photoId
    ){
        deletePhotoUseCase.execute(photoId);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PatchMapping("/photos/{photoId}")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<PhotoViewResponse> updatePhotoCaption(
            @PathVariable UUID photoId,
            @RequestBody @Valid CreatePhotoRequest updateRequest
    ){
        Photo photo = updatePhotoCaptionUseCase.execute(photoId, updateRequest.caption());
        return ResponseEntity.ok(albumWebMapper.toPhotoResponse(photo));
    }

    @Override
    @PostMapping("/{albumId}/import-google-photos")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> importGooglePhotos(
            @PathVariable UUID albumId,
            @RequestBody @Valid ImportGooglePhotosRequest request,
            @AuthenticationPrincipal Jwt jwt
    ){
        UUID userId = UUID.fromString(jwt.getClaimAsString("sub"));
        importGooglePhotosUseCase.execute(new ImportGooglePhotosCommand(albumId, request.googlePhotosUrl(), userId));
        return ResponseEntity.accepted().build();
    }

    @Override
    @PostMapping("/import-callback")
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<Void> importCallback(@RequestBody @Valid N8nImportCallbackRequest request){
        processImportCallbackUseCase.execute(albumWebMapper.toProcessImportCallbackCommand(request));
        return ResponseEntity.ok().build();
    }

}