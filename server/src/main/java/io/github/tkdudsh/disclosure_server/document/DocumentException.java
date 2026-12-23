package io.github.tkdudsh.disclosure_server.document;

// Why: 원문을 못 주는 이유를 컨트롤러까지 그대로 전달한다
public class DocumentException extends RuntimeException {

    private final DocumentError error;

    public DocumentException(DocumentError error) {
        super(error.message());
        this.error = error;
    }

    public DocumentError getError() {
        return error;
    }
}
