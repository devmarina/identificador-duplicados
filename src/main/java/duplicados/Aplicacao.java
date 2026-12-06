package duplicados;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Uso: java duplicados.Aplicacao <diretório> [threads] */
public class Aplicacao {

    private static final int THREADS_MINIMO = 3;
    private static final int THREADS_PADRAO = 4;
    private static final int CAPACIDADE_FILA = 50;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java duplicados.Aplicacao <diretório> [threads]");
            System.exit(1);
        }

        Path raiz = Path.of(args[0]);
        if (!Files.isDirectory(raiz)) {
            System.err.println("Diretório inválido: " + raiz);
            System.exit(1);
        }

        int threads = THREADS_PADRAO;
        if (args.length > 1) {
            try {
                threads = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Número de threads inválido: " + args[1]);
                System.exit(1);
            }
            if (threads < THREADS_MINIMO) {
                System.err.println("O número de threads deve ser pelo menos " + THREADS_MINIMO + ".");
                System.exit(1);
            }
        }

        RegistroArquivos registro = new RegistroConsole();
        int falhas = executar(raiz, threads, registro);
        System.out.println();
        System.out.println("Falhas: " + falhas);
    }

    /** Calcula o hash de todos os arquivos de raiz e envia cada um ao registro. Retorna o número de falhas. */
    static int executar(Path raiz, int threads, RegistroArquivos registro) {
        BlockingQueue<ArquivoInfo> fila = new ArrayBlockingQueue<>(CAPACIDADE_FILA);
        Varredor varredor = new Varredor(raiz, fila);
        Thread threadVarredor = new Thread(varredor, "varredor");
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        int falhas = 0;

        threadVarredor.start();
        try {
            List<Future<ArquivoHash>> hashes = new ArrayList<>();
            while (true) {
                ArquivoInfo info = fila.take();
                if (info == Varredor.FIM) {
                    break;
                }
                hashes.add(pool.submit(new CalculadorHash(info, registro)));
            }
            threadVarredor.join();
            falhas += varredor.getErros();

            for (Future<ArquivoHash> f : hashes) {
                try {
                    f.get();
                } catch (ExecutionException e) {
                    falhas++;
                    System.err.println("Falha ao calcular hash: " + e.getCause());
                }
            }

            pool.shutdown();
            if (!pool.awaitTermination(1, TimeUnit.MINUTES)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            threadVarredor.interrupt();
            pool.shutdownNow();
        } finally {
            if (!pool.isTerminated()) {
                pool.shutdownNow();
            }
        }
        return falhas;
    }
}
