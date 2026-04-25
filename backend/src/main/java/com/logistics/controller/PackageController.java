package com.logistics.controller;

import com.logistics.entity.ShipmentPackage;
import com.logistics.service.PackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/packages")
@CrossOrigin(origins = "*")
public class PackageController {

    @Autowired
    private PackageService packageService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPackages() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ShipmentPackage> packages = packageService.getAllPackages();
            result.put("success", true);
            result.put("data", packages);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取包裹列表失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPackageById(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            ShipmentPackage pkg = packageService.getPackageById(id);
            if (pkg == null) {
                result.put("success", false);
                result.put("message", "包裹不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", pkg);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取包裹失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/no/{packageNo}")
    public ResponseEntity<Map<String, Object>> getPackageByNo(@PathVariable String packageNo) {
        Map<String, Object> result = new HashMap<>();
        try {
            ShipmentPackage pkg = packageService.getPackageByNo(packageNo);
            if (pkg == null) {
                result.put("success", false);
                result.put("message", "包裹不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", pkg);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取包裹失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Map<String, Object>> getPackagesByOrderId(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<ShipmentPackage> packages = packageService.getPackagesByOrderId(orderId);
            result.put("success", true);
            result.put("data", packages);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取订单包裹失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updatePackageStatus(
            @PathVariable String id, 
            @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String statusStr = params.get("status");
            ShipmentPackage.PackageStatus status = ShipmentPackage.PackageStatus.valueOf(statusStr);
            ShipmentPackage pkg = packageService.updatePackageStatus(id, status);
            if (pkg == null) {
                result.put("success", false);
                result.put("message", "包裹不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", pkg);
            result.put("message", "包裹状态更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新包裹状态失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
