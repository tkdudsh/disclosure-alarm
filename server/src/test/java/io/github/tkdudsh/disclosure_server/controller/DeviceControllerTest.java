package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.DeviceRegisterRequest;
import io.github.tkdudsh.disclosure_server.push.DeviceRequestException;
import io.github.tkdudsh.disclosure_server.service.DeviceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Why: 앱이 보내는 JSON이 그대로 읽히는지, 오류가 {code, message}로 나가는지 확인한다
@WebMvcTest(DeviceController.class)
class DeviceControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean DeviceService deviceService;

    private static final String BODY = """
            {"pushToken":"ExponentPushToken[abc]","platform":"ios","stockCodes":["005930"],
             "settings":{"deadlineAlerts":true,"notifyDayBefore":false,"notifyDayOf":true,"newDisclosureAlerts":false}}
            """;

    @Test
    void 등록_JSON을_읽어_서비스에_넘기고_204() throws Exception {
        mvc.perform(post("/api/devices").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isNoContent());

        verify(deviceService).register(new DeviceRegisterRequest("ExponentPushToken[abc]", "ios",
                List.of("005930"), new DeviceRegisterRequest.Settings(true, false, true, false)));
    }

    @Test
    void 해제는_토큰을_넘기고_204() throws Exception {
        mvc.perform(post("/api/devices/unregister").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pushToken\":\"ExponentPushToken[abc]\"}"))
                .andExpect(status().isNoContent());

        verify(deviceService).unregister("ExponentPushToken[abc]");
    }

    @Test
    void 검사_실패는_400과_code() throws Exception {
        doThrow(new DeviceRequestException("TOO_MANY_STOCKS", "종목은 50개까지예요"))
                .when(deviceService).register(any());

        mvc.perform(post("/api/devices").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("TOO_MANY_STOCKS"))
                .andExpect(jsonPath("$.message").value("종목은 50개까지예요"));
    }

    @Test
    void 깨진_JSON도_code가_있는_400() throws Exception {
        mvc.perform(post("/api/devices").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}
