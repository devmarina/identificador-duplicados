package duplicados;

import java.nio.file.Path;

/** Resultado do hash de um arquivo. Imutável. */
public record ArquivoHash(Path caminho, long tamanho, String hash) {
}
