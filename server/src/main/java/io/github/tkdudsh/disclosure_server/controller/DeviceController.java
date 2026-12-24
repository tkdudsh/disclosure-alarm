package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.ApiErrorResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DeviceRegisterRequest;
import io.github.tkdudsh.disclosure_server.controller.dto.DeviceUnregisterRequest;
import io.github.tkdudsh.disclosure_server.push.DeviceRequestException;
import io.github.tkdudsh.disclosure_server.service.DeviceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 푸시 알림을 받을 기기 등록.
// 한계: 로그인이 없어서 푸시 토큰을 아는 사람은 그 기기의 종목·설정을 바꾸거나 지울 수 있다.
//       지금은 받아들인다. 누구나 기기를 만들 수 있고 호출 횟수 제한도 없다.
@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    // Why: 같은 토큰이 동시에 두 번 오면 DB 중복 오류가 나고, 그 오류 로그에 토큰 전체가 찍힌다.
    //      한 번에 하나씩 처리해서 막는다. 서버가 한 대일 때만 통한다
    private final Object lock = new Object();

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    /** POST /api/devices : 등록 또는 갱신 */
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)   // Why: 앱에 돌려줄 값이 없다
    public void register(@RequestBody DeviceRegisterRequest request) {
        synchronized (lock) {
            deviceService.register(request);
        }
    }

    /** POST /api/devices/unregister */
    // Why: 토큰이 주소에 남지 않도록 DELETE /devices/{token} 대신 본문으로 받는다
    @PostMapping("/unregister")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unregister(@RequestBody DeviceUnregisterRequest request) {
        synchronized (lock) {
            deviceService.unregister(request.pushToken());
        }
    }

    @ExceptionHandler(DeviceRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handle(DeviceRequestException e) {
        return new ApiErrorResponse(e.getCode(), e.getMessage());
    }

    // Why: JSON이 깨졌거나 값의 종류가 틀려도 앱이 같은 모양의 오류를 받는다
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleUnreadable() {
        return new ApiErrorResponse("INVALID_REQUEST", "요청 형식이 맞지 않아요");
    }
}
