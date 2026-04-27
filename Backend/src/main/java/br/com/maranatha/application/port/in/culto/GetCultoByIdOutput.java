package br.com.maranatha.application.port.in.culto;

import br.com.maranatha.domain.model.Culto;

public record GetCultoByIdOutput(
        Culto culto,
        boolean hasLinkedAlbum
) {
}
