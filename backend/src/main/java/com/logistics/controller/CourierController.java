package com.logistics.controller;

import com.logistics.entity.Courier;
import com.logistics.service.CourierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/couriers")
@CrossOrigin(origins = "*")
public class CourierController {

    @Autowired
    private CourierService courierService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCouriers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Courier> couriers = courierService.getAllCouriers();
            result.put("success", true);
            result.put("data", couriers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取快递员列表失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getCourierById(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Courier courier = courierService.getCourierById(id);
            if (courier == null) {
                result.put("success", false);
                result.put("message", "快递员不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", courier);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取快递员失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/site/{siteId}")
    public ResponseEntity<Map<String, Object>> getCouriersBySite(@PathVariable String siteId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Courier> couriers = courierService.getCouriersBySite(siteId);
            result.put("success", true);
            result.put("data", couriers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取站点快递员失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/available")
    public ResponseEntity<Map<String, Object>> getAvailableCouriers() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Courier> couriers = courierService.findAllAvailableCouriers();
            result.put("success", true);
            result.put("data", couriers);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取可用快递员失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
