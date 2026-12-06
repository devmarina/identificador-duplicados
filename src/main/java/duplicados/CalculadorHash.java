package duplicados;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.concurrent.Callable;

/** Calcula o SHA-256 de um arquivo, lendo em blocos, e registra o resultado. */
public class CalculadorHash implements Callable<ArquivoHash> {

    private static final int TAMANHO_BLOCO = 64 * 1024;

    private final ArquivoInfo info;
    private final RegistroArquivos registro;

    public CalculadorHash(ArquivoInfo info, RegistroArquivos registro) {
        this.info = info;
        this.registro = registro;
    }

    @Override
    public ArquivoHash call() throws IOException, InterruptedException {
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }

        byte[] buffer = new byte[TAMANHO_BLOCO];
        try (InputStream in = Files.newInputStream(info.caminho())) {
            int lidos;
            while ((lidos = in.read(buffer)) != -1) {
                if (Thread.currentThread().isInterrupted()) {
                    throw new InterruptedException("Cálculo cancelado: " + info.caminho());
                }
                md.update(buffer, 0, lidos);
            }
        }
        ArquivoHash resultado = new ArquivoHash(info.caminho(), info.tamanho(), HexFormat.of().formatHex(md.digest()));
        registro.registrar(resultado);
        return resultado;
    }
}
