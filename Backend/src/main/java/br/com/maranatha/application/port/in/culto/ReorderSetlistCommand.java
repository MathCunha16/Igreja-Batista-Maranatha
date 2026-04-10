package br.com.maranatha.application.port.in.culto;

import java.util.List;
import java.util.UUID;

public record ReorderSetlistCommand(
        UUID cultoId,
        List<SetListItemCommand> setList
) {
}
