package com.complisutra.rcsa.controller;

import com.complisutra.rcsa.dto.RcsaApproveRequest;
import com.complisutra.rcsa.entity.RcsaResult;
import com.complisutra.rcsa.service.RcsaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/complisutra/v1/rcsa")
public class RcsaController {

    private final RcsaService rcsaService;

    public RcsaController(RcsaService rcsaService) {
        this.rcsaService = rcsaService;
    }

    @PostMapping("/approve")
    public ResponseEntity<RcsaResult> approve(
            @RequestBody RcsaApproveRequest request) {

        RcsaResult response = rcsaService.approve(request);

        return ResponseEntity.ok(response);
    }
}