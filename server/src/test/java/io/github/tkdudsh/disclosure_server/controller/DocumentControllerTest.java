package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.document.DocumentError;
import io.github.tkdudsh.disclosure_server.document.DocumentException;
import io.github.tkdudsh.disclosure_server.document.DocumentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Why: 성공하면 HTML, 실패하면 code가 있는 JSON이 나가는지 확인한다
@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean DocumentService documentService;

    @Test
    void HTML을_UTF8로_준다() throws Exception {
        when(documentService.html("20261222000001")).thenReturn("<!doctype html><p>본문</p>");

        mvc.perform(get("/api/disclosures/20261222000001/document"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/html;charset=UTF-8"))
                .andExpect(content().string("<!doctype html><p>본문</p>"));
    }

    @Test
    void 오류는_code가_있는_JSON() throws Exception {
        when(documentService.html("20261222000001"))
                .thenThrow(new DocumentException(DocumentError.DART_NO_FILE));

        mvc.perform(get("/api/disclosures/20261222000001/document"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("DART_NO_FILE"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
