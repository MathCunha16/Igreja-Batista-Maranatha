package br.com.maranatha.adapter.in.web.album;

import br.com.maranatha.adapter.in.web.album.dto.AlbumViewResponse;
import br.com.maranatha.adapter.in.web.album.dto.CreateAlbumRequest;
import br.com.maranatha.adapter.in.web.util.UriLocationBuilderHelper;
import br.com.maranatha.application.port.in.album.CreateAlbumCommand;
import br.com.maranatha.application.port.in.album.CreateAlbumUseCase;
import br.com.maranatha.domain.model.Album;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/albums")
public class AlbumController implements AlbumApi {

    private final CreateAlbumUseCase createAlbumUseCase;
    private final AlbumWebMapper albumWebMapper;
    private final UriLocationBuilderHelper uriLocationBuilderHelper;

    public AlbumController(CreateAlbumUseCase createAlbumUseCase, AlbumWebMapper albumWebMapper, UriLocationBuilderHelper uriLocationBuilderHelper) {
        this.createAlbumUseCase = createAlbumUseCase;
        this.albumWebMapper = albumWebMapper;
        this.uriLocationBuilderHelper = uriLocationBuilderHelper;
    }

    @Override
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ADMIN')")
    public ResponseEntity<AlbumViewResponse> create(CreateAlbumRequest request, MultipartFile file) {
        CreateAlbumCommand command = albumWebMapper.toCommand(request, file);
        Album album = createAlbumUseCase.execute(command);
        URI location = uriLocationBuilderHelper.buildLocationUri(album.getId());
        return ResponseEntity.created(location).body(albumWebMapper.toResponse(album));
    }
}
