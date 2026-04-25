package com.logistics.controller;

import com.logistics.dto.FeeCalculateRequest;
import com.logistics.dto.FeeCalculateResponse;
import com.logistics.service.FeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/fee")
@CrossOrigin(origins = "*")
public class FeeController {

    @Autowired
    private FeeService feeService;

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculateFee(@Valid @RequestBody FeeCalculateRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            FeeCalculateResponse response = feeService.calculateFee(request);
            result.put("success", true);
            result.put("data", response);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "费用计算失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
