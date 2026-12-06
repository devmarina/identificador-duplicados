package duplicados;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

/** Percorre o diretório e envia os arquivos regulares para a fila. */
public class Varredor implements Runnable {

    /** Marcador de fim da varredura (poison pill). */
    public static final ArquivoInfo FIM = new ArquivoInfo(Path.of(""), -1);

    private final Path raiz;
    private final BlockingQueue<ArquivoInfo> fila;
    private final AtomicInteger erros = new AtomicInteger();

    public Varredor(Path raiz, BlockingQueue<ArquivoInfo> fila) {
        this.raiz = raiz;
        this.fila = fila;
    }

    public int getErros() {
        return erros.get();
    }

    @Override
    public void run() {
        try {
            Files.walkFileTree(raiz, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path arq, BasicFileAttributes attrs) {
                    if (!attrs.isRegularFile()) {
                        return FileVisitResult.CONTINUE;
                    }
                    try {
                        fila.put(new ArquivoInfo(arq, attrs.size()));
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return FileVisitResult.TERMINATE;
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path arq, IOException e) {
                    erros.incrementAndGet();
                    System.err.println("Não foi possível acessar: " + arq + " (" + e.getMessage() + ")");
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            erros.incrementAndGet();
            System.err.println("Erro na varredura: " + e.getMessage());
        } finally {
            try {
                fila.put(FIM);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                fila.offer(FIM);
            }
        }
    }
}
