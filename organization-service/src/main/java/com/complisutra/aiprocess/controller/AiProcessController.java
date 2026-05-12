package com.complisutra.aiprocess.controller;

import com.complisutra.aiprocess.dto.*;
import com.complisutra.aiprocess.service.AiProcessService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-process")
public class AiProcessController {

    private final AiProcessService service;

    public AiProcessController(AiProcessService service) {
        this.service = service;
    }

    // CREATE → DRAFT
    @PostMapping
    public AiProcessResponse create(@RequestBody AiProcessRequest request) {
        return service.create(request);
    }

    // SUBMIT → VALIDATED
    @PostMapping("/{id}/submit")
    public AiProcessResponse submit(@PathVariable Long id) {
        return service.submit(id);
    }

    // REJECT → REJECTED
    @PostMapping("/{id}/reject")
    public AiProcessResponse reject(@PathVariable Long id) {
        return service.reject(id);
    }

    // GET BY STATUS
    @GetMapping("/status/{status}")
    public List<AiProcessResponse> getByStatus(
            @PathVariable String status) {

        return service.getByStatus(status);
    }
}