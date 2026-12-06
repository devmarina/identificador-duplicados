package duplicados;

/** Recebe os arquivos já com hash calculado. */
public interface RegistroArquivos {
    void registrar(ArquivoHash arquivo);
}
