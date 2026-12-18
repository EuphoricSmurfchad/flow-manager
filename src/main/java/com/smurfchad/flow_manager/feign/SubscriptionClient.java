package com.smurfchad.flow_manager.feign;


import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.smurfchad.flow_manager.dto.UserDto;

@Component
@FeignClient(name = "subscription-service")
public interface SubscriptionClient {

    @Cacheable(value = "users", key = "#email.trim().toLowerCase()")
    @GetMapping("/api/v1/users/{email}")
    UserDto getUser(@PathVariable String email);

    @CachePut(value = "users", key = "#email.trim().toLowerCase()")
    @PostMapping("/api/v1/users")
    UserDto createUser(UserDto userDto);

}
