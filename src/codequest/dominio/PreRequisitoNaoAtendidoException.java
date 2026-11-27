package codequest.dominio;

public class PreRequisitoNaoAtendidoException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PreRequisitoNaoAtendidoException(String mensagem) {
        super(mensagem);
    }
}
