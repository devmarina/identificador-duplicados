# Identificador Concorrente de Arquivos Duplicados

Trabalho Prático 2 (Tema 6) – Desenvolvimento de Software Concorrente – UFC Russas

Integrantes:
- Marina de Lima Freire (557548)
- Rafael Freitas Dantas (537800)

## Como compilar e executar

Requer Java 17 ou superior. Sem dependências externas.

```
./compilar.sh
java -cp out duplicados.GeradorDadosTeste dados_teste
./executar.sh dados_teste 4
```

O segundo argumento de `executar.sh` é o número de threads do pool (mínimo 3, padrão 4).

## Funcionamento

1. `Varredor` percorre o diretório e coloca os arquivos em uma `BlockingQueue`, terminando com um marcador de fim.
2. `Aplicacao` retira os arquivos da fila e submete ao `ExecutorService` uma tarefa `CalculadorHash` por arquivo.
3. Cada tarefa calcula o SHA-256 e entrega o resultado a um `RegistroArquivos`.

## Classes

| Classe | Função |
|---|---|
| `ArquivoInfo`, `ArquivoHash` | Dados imutáveis (records) |
| `RegistroArquivos` | Interface que recebe os arquivos com hash |
| `RegistroConsole` | Implementação que imprime no console |
| `Varredor` | `Runnable` que percorre o diretório |
| `CalculadorHash` | `Callable<ArquivoHash>` que calcula o SHA-256 |
| `Aplicacao` | `main`, pool de threads e encerramento |
| `GeradorDadosTeste` | Cria uma pasta de teste |
