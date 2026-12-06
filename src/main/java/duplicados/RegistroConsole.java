package duplicados;

/** Registro que apenas imprime cada arquivo no console. */
public class RegistroConsole implements RegistroArquivos {
    @Override
    public void registrar(ArquivoHash a) {
        System.out.println(a.hash().substring(0, 12) + "  " + a.tamanho() + " bytes  " + a.caminho());
    }
}
