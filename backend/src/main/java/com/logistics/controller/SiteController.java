package com.logistics.controller;

import com.logistics.entity.Site;
import com.logistics.service.SiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sites")
@CrossOrigin(origins = "*")
public class SiteController {

    @Autowired
    private SiteService siteService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllSites() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Site> sites = siteService.getAllSites();
            result.put("success", true);
            result.put("data", sites);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取站点列表失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSiteById(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            Site site = siteService.getSiteById(id);
            if (site == null) {
                result.put("success", false);
                result.put("message", "站点不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", site);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/area/{area}")
    public ResponseEntity<Map<String, Object>> getSiteByArea(@PathVariable String area) {
        Map<String, Object> result = new HashMap<>();
        try {
            Site site = siteService.getSiteByArea(area);
            if (site == null) {
                result.put("success", false);
                result.put("message", "未找到覆盖该区域的站点");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", site);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createSite(@RequestBody Site site) {
        Map<String, Object> result = new HashMap<>();
        try {
            Site created = siteService.createSite(site);
            result.put("success", true);
            result.put("data", created);
            result.put("message", "站点创建成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "创建站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSite(@PathVariable String id, @RequestBody Site site) {
        Map<String, Object> result = new HashMap<>();
        try {
            Site updated = siteService.updateSite(id, site);
            if (updated == null) {
                result.put("success", false);
                result.put("message", "站点不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", updated);
            result.put("message", "站点更新成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteSite(@PathVariable String id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean deleted = siteService.deleteSite(id);
            if (!deleted) {
                result.put("success", false);
                result.put("message", "站点不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("message", "站点删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/type/hubs")
    public ResponseEntity<Map<String, Object>> getHubs() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Site> hubs = siteService.getHubs();
            result.put("success", true);
            result.put("data", hubs);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取中转中心失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{hubId}/subsites")
    public ResponseEntity<Map<String, Object>> getSubSites(@PathVariable String hubId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Site> subSites = siteService.getSubSites(hubId);
            result.put("success", true);
            result.put("data", subSites);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取子站点失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
