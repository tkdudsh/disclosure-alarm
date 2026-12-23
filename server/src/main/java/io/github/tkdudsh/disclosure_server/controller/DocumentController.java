package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.DocumentErrorResponse;
import io.github.tkdudsh.disclosure_server.document.DocumentError;
import io.github.tkdudsh.disclosure_server.document.DocumentException;
import io.github.tkdudsh.disclosure_server.document.DocumentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Why: 원문은 JSON이 아니라 HTML을 주고 오류 모양도 달라서 AppApiController와 나눈다
@RestController
@RequestMapping("/api")
public class DocumentController {

    private static final String HTML_UTF8 = "text/html;charset=UTF-8";

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /** 예: GET /api/disclosures/20261222000001/document */
    @GetMapping("/disclosures/{rceptNo}/document")
    public ResponseEntity<String> document(@PathVariable String rceptNo) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(HTML_UTF8))
                .body(documentService.html(rceptNo));
    }

    // Why: 이 컨트롤러에서 난 원문 오류만 code가 있는 JSON으로 바꾼다
    @ExceptionHandler(DocumentException.class)
    public ResponseEntity<DocumentErrorResponse> handle(DocumentException e) {
        DocumentError error = e.getError();
        return ResponseEntity.status(error.status())
                .contentType(MediaType.APPLICATION_JSON)
                .body(new DocumentErrorResponse(error.name(), error.message()));
    }
}
