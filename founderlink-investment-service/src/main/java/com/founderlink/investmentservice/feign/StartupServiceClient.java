package com.founderlink.investmentservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.founderlink.investmentservice.dto.client.StartupResponse;

@FeignClient(name = "founderlink-startup-service")
public interface StartupServiceClient {

    @GetMapping("/api/startups/name/{startupName}")
    StartupResponse getStartupByName(@PathVariable("startupName") String startupName);
}