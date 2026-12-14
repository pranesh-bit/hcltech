package com.hcl.day26.controller;

import com.hcl.day26.service.PlatformStatusService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/platform")
public class PlatformStatusController {

    private final PlatformStatusService statusService;

    public PlatformStatusController(PlatformStatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping("/info")
    public Map<String, Object> info() {
        return statusService.getPlatformSummary();
    }
}
