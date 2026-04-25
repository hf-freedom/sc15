package com.logistics.controller;

import com.logistics.dto.CreateOrderRequest;
import com.logistics.entity.Order;
import com.logistics.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.createOrder(request);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "订单创建成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "订单创建失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<Order> orders = orderService.getAllOrders();
            result.put("success", true);
            result.put("data", orders);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取订单列表失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", order);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取订单失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/no/{orderNo}")
    public ResponseEntity<Map<String, Object>> getOrderByNo(@PathVariable String orderNo) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.getOrderByNo(orderNo);
            if (order == null) {
                result.put("success", false);
                result.put("message", "订单不存在");
                return ResponseEntity.notFound().build();
            }
            result.put("success", true);
            result.put("data", order);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取订单失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/pickup")
    public ResponseEntity<Map<String, Object>> pickupOrder(@PathVariable String orderId, @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String courierId = params.get("courierId");
            Order order = orderService.pickupOrder(orderId, courierId);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "揽收成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "揽收失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/arrive")
    public ResponseEntity<Map<String, Object>> arriveAtSite(@PathVariable String orderId, @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String siteId = params.get("siteId");
            Order order = orderService.arriveAtSite(orderId, siteId);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "到达站点成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/sign")
    public ResponseEntity<Map<String, Object>> signOrder(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.signOrder(orderId);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "签收成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "签收失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/delivery-failed")
    public ResponseEntity<Map<String, Object>> deliveryFailed(
            @PathVariable String orderId,
            @RequestBody Map<String, String> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String reason = params.get("reason");
            String actionStr = params.get("action");
            Order.FailureAction action = Order.FailureAction.valueOf(actionStr);
            
            Order order = orderService.deliveryFailed(orderId, reason, action);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "派送失败记录成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "操作失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/redirect")
    public ResponseEntity<Map<String, Object>> redirectDelivery(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.redirectDelivery(orderId);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "重新派送成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "重新派送失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            Order order = orderService.cancelOrder(orderId);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "取消订单成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "取消订单失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    @PostMapping("/process-pending")
    public ResponseEntity<Map<String, Object>> processPendingAssignments() {
        Map<String, Object> result = new HashMap<>();
        try {
            orderService.processPendingAssignments();
            result.put("success", true);
            result.put("message", "处理待分配订单成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "处理失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
