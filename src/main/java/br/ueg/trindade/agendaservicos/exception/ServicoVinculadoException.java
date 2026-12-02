package br.ueg.trindade.agendaservicos.exception;

public class ServicoVinculadoException extends RuntimeException {

    public ServicoVinculadoException(String mensagem) {
        super(mensagem);
    }
}