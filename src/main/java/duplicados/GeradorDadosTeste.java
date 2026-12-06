package duplicados;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Cria uma pasta de teste com duplicados, arquivos vazios e um arquivo sem permissão. */
public class GeradorDadosTeste {

    public static void main(String[] args) throws IOException {
        Path base = Path.of(args.length > 0 ? args[0] : "dados_teste");
        Files.createDirectories(base.resolve("sub/profunda"));
        Files.createDirectories(base.resolve("outra"));

        escrever(base.resolve("a.txt"), "conteudo repetido");
        escrever(base.resolve("sub/copia_a.txt"), "conteudo repetido");
        escrever(base.resolve("sub/profunda/copia_a2.txt"), "conteudo repetido");

        // mesmo tamanho, conteúdo diferente
        escrever(base.resolve("x1.txt"), "abcdefgh");
        escrever(base.resolve("outra/x2.txt"), "abcdefgi");

        // vazios
        Files.createFile(base.resolve("vazio1.txt"));
        Files.createFile(base.resolve("outra/vazio2.txt"));

        // arquivos grandes iguais
        byte[] grande = new byte[5 * 1024 * 1024];
        new Random(1).nextBytes(grande);
        Files.write(base.resolve("grande.bin"), grande);
        Files.write(base.resolve("outra/grande_copia.bin"), grande);

        // muitos arquivos pequenos (mais tarefas que threads)
        Random r = new Random(2);
        for (int i = 0; i < 60; i++) {
            byte[] b = new byte[1024 + r.nextInt(2048)];
            r.nextBytes(b);
            Files.write(base.resolve("sub/p" + i + ".dat"), b);
            if (i % 5 == 0) {
                Files.write(base.resolve("outra/p" + i + "_copia.dat"), b);
            }
        }

        // arquivo sem permissão de leitura (pode não ter efeito se executado como root)
        Path restrito = base.resolve("sem_permissao.txt");
        escrever(restrito, "nao deve ser lido");
        restrito.toFile().setReadable(false);

        System.out.println("Dados de teste criados em: " + base.toAbsolutePath());
    }

    private static void escrever(Path p, String texto) throws IOException {
        Files.write(p, texto.getBytes(StandardCharsets.UTF_8));
    }
}
