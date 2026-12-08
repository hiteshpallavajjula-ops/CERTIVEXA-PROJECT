package com.klef.ms.sdp.certivexa.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.certivexa.dto.UserResponse;

@FeignClient(name = "UserService", configuration = UserClientConfig.class)
public interface UserClient {

    @GetMapping("/certivexa/users/display/{userId}")
    UserResponse getUserById(@PathVariable Long userId);
}
