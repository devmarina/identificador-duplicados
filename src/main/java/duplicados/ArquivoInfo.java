package duplicados;

import java.nio.file.Path;

/** Arquivo encontrado na varredura, ainda sem hash. Imutável. */
public record ArquivoInfo(Path caminho, long tamanho) {
}
