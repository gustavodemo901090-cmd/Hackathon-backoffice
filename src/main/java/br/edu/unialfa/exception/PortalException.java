package br.edu.unialfa.exception;

public class PortalException extends Exception {

    public PortalException(String mensagem) {
        super(mensagem);
    }

    public PortalException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
