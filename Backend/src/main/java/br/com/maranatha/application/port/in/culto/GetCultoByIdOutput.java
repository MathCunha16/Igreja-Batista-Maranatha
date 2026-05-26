package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;

import java.util.UUID;

public record GetCultoByIdOutput(
        Culto culto,
        UUID linkedAlbumId
) {
}
