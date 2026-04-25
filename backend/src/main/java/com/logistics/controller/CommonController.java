package com.logistics.controller;

import com.logistics.entity.Courier;
import com.logistics.entity.Site;
import com.logistics.service.CourierService;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/common")
@CrossOrigin(origins = "*")
public class CommonController {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private CourierService courierService;

    @GetMapping("/areas")
    public ResponseEntity<Map<String, Object>> getAreas() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", dataStore.getAreas());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/sites")
    public ResponseEntity<Map<String, Object>> getSites() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", dataStore.getSites().values());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/couriers")
    public ResponseEntity<Map<String, Object>> getCouriers() {
        Map<String, Object> result = new HashMap<>();
        List<Courier> couriers = courierService.getAllCouriers();
        result.put("success", true);
        result.put("data", couriers);
        return ResponseEntity.ok(result);
    }
}
