package com.logistics.service;

import com.logistics.dto.CreateOrderRequest;
import com.logistics.dto.FeeCalculateRequest;
import com.logistics.dto.FeeCalculateResponse;
import com.logistics.entity.*;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private DataStore dataStore;

    @Autowired
    private FeeService feeService;

    @Autowired
    private CourierService courierService;

    @Autowired
    private TransitService transitService;

    private int orderSequence = 0;

    public Order createOrder(CreateOrderRequest request) {
        String orderNo = generateOrderNo();

        FeeCalculateRequest feeRequest = new FeeCalculateRequest(
                request.getWeight(),
                request.getVolume(),
                request.getSenderArea(),
                request.getReceiverArea(),
                request.getUrgent(),
                request.getInsured(),
                request.getInsuredAmount()
        );
        FeeCalculateResponse feeResponse = feeService.calculateFee(feeRequest);

        Site senderSite = findSiteByArea(request.getSenderArea());
        Site receiverSite = findSiteByArea(request.getReceiverArea());

        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setOrderNo(orderNo);

        order.setSenderName(request.getSenderName());
        order.setSenderPhone(request.getSenderPhone());
        order.setSenderAddress(request.getSenderAddress());
        order.setSenderArea(request.getSenderArea());

        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setReceiverAddress(request.getReceiverAddress());
        order.setReceiverArea(request.getReceiverArea());

        order.setWeight(request.getWeight());
        order.setVolume(request.getVolume());
        order.setUrgent(request.getUrgent());
        order.setInsured(request.getInsured());
        order.setInsuredAmount(request.getInsuredAmount());

        order.setTotalFee(feeResponse.getTotalFee());
        order.setWeightFee(feeResponse.getWeightFee());
        order.setDistanceFee(feeResponse.getDistanceFee());
        order.setUrgentFee(feeResponse.getUrgentFee());
        order.setInsuredFee(feeResponse.getInsuredFee());

        order.setStatus(Order.OrderStatus.PENDING_ASSIGNMENT);
        order.setSenderSiteId(senderSite != null ? senderSite.getId() : null);
        order.setReceiverSiteId(receiverSite != null ? receiverSite.getId() : null);

        order.setPackageIds(splitPackages(order));

        List<TrajectoryRecord> trajectories = new ArrayList<>();
        trajectories.add(createTrajectoryRecord(order.getId(), 1,
                TrajectoryRecord.TrajectoryType.ORDER_PLACED,
                "订单已创建",
                "系统"));
        order.setTrajectories(trajectories);

        order.setOrderTime(LocalDateTime.now());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        dataStore.getOrders().put(order.getId(), order);

        if (senderSite != null) {
            Courier pickupCourier = courierService.findAvailableCourier(senderSite.getId(), request.getSenderArea());
            if (pickupCourier != null) {
                assignPickupCourier(order, pickupCourier);
            }
        }

        if (senderSite != null && receiverSite != null) {
            List<TransitNode> transitNodes = transitService.generateTransitNodes(
                    order.getId(), senderSite.getId(), receiverSite.getId());
            order.setTransitNodes(transitNodes);
        }

        return order;
    }

    public Order assignPickupCourier(Order order, Courier courier) {
        if (!courier.canAcceptTask()) {
            order.setStatus(Order.OrderStatus.PENDING_ASSIGNMENT);
            order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                    order.getTrajectories().size() + 1,
                    TrajectoryRecord.TrajectoryType.COURIER_ASSIGNED,
                    "快递员任务已满，订单进入待分配状态",
                    "系统"));
            return order;
        }

        courier.setCurrentTasks(courier.getCurrentTasks() + 1);
        courier.setUpdatedAt(LocalDateTime.now());
        dataStore.getCouriers().put(courier.getId(), courier);

        order.setPickupCourierId(courier.getId());
        order.setStatus(Order.OrderStatus.WAITING_FOR_PICKUP);

        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.COURIER_ASSIGNED,
                "已分配揽件快递员：" + courier.getName(),
                "系统"));
        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.WAITING_PICKUP,
                "等待快递员揽收",
                "系统"));

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order pickupOrder(String orderId, String courierId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != Order.OrderStatus.WAITING_FOR_PICKUP) {
            throw new RuntimeException("订单状态不正确，无法揽收");
        }

        if (!courierId.equals(order.getPickupCourierId())) {
            throw new RuntimeException("只能由分配的快递员揽收");
        }

        order.setStatus(Order.OrderStatus.PICKED_UP);
        order.setPickupTime(LocalDateTime.now());

        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.PICKED_UP,
                "快递已揽收",
                order.getPickupCourierId()));

        order.setStatus(Order.OrderStatus.IN_TRANSIT);
        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.IN_TRANSIT,
                "快递运输中",
                "系统"));

        if (order.getTransitNodes() != null && !order.getTransitNodes().isEmpty()) {
            TransitNode firstNode = order.getTransitNodes().get(0);
            firstNode.setStatus(TransitNode.NodeStatus.DEPARTED);
            firstNode.setDepartureTime(LocalDateTime.now());
        }

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order arriveAtSite(String orderId, String siteId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getTransitNodes() == null) {
            return order;
        }

        for (TransitNode node : order.getTransitNodes()) {
            if (siteId.equals(node.getSiteId()) && node.getStatus() == TransitNode.NodeStatus.PENDING) {
                node.setStatus(TransitNode.NodeStatus.ARRIVED);
                node.setActualArrivalTime(LocalDateTime.now());

                Site site = dataStore.getSites().get(siteId);
                order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                        order.getTrajectories().size() + 1,
                        TrajectoryRecord.TrajectoryType.ARRIVED_AT_STATION,
                        "快递已到达" + (site != null ? site.getName() : "站点"),
                        "系统"));

                if (node.getNodeType() == TransitNode.NodeType.RECEIVER_SITE) {
                    order.setStatus(Order.OrderStatus.WAITING_FOR_DELIVERY);
                    assignDeliveryCourier(order, siteId);
                }

                break;
            }
        }

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order assignDeliveryCourier(Order order, String siteId) {
        Courier deliveryCourier = courierService.findAvailableCourier(siteId, order.getReceiverArea());

        if (deliveryCourier != null) {
            deliveryCourier.setCurrentTasks(deliveryCourier.getCurrentTasks() + 1);
            deliveryCourier.setUpdatedAt(LocalDateTime.now());
            dataStore.getCouriers().put(deliveryCourier.getId(), deliveryCourier);

            order.setDeliveryCourierId(deliveryCourier.getId());
            order.setStatus(Order.OrderStatus.OUT_FOR_DELIVERY);

            order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                    order.getTrajectories().size() + 1,
                    TrajectoryRecord.TrajectoryType.OUT_FOR_DELIVERY,
                    "快递员 " + deliveryCourier.getName() + " 正在派送中，电话：" + deliveryCourier.getPhone(),
                    "系统"));
        } else {
            order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                    order.getTrajectories().size() + 1,
                    TrajectoryRecord.TrajectoryType.ARRIVED_AT_STATION,
                    "快递已到达目的站点，等待分配派送员",
                    "系统"));
        }

        return order;
    }

    public Order signOrder(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {
            throw new RuntimeException("订单状态不正确，无法签收");
        }

        order.setStatus(Order.OrderStatus.SIGNED);
        order.setSignTime(LocalDateTime.now());
        order.setDeliveryTime(LocalDateTime.now());

        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.SIGNED,
                "快递已签收",
                order.getDeliveryCourierId()));

        if (order.getDeliveryCourierId() != null) {
            Courier courier = dataStore.getCouriers().get(order.getDeliveryCourierId());
            if (courier != null && courier.getCurrentTasks() > 0) {
                courier.setCurrentTasks(courier.getCurrentTasks() - 1);
                courier.setUpdatedAt(LocalDateTime.now());
                dataStore.getCouriers().put(courier.getId(), courier);
            }
        }

        if (order.getTransitNodes() != null) {
            for (TransitNode node : order.getTransitNodes()) {
                node.setStatus(TransitNode.NodeStatus.COMPLETED);
            }
        }

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order deliveryFailed(String orderId, String reason, Order.FailureAction action) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        order.setStatus(Order.OrderStatus.DELIVERY_FAILED);
        order.setFailureReason(reason);
        order.setFailureAction(action);

        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.DELIVERY_FAILED,
                "派送失败：" + reason + "，处理方式：" + action.name(),
                "系统"));

        if (order.getDeliveryCourierId() != null) {
            Courier courier = dataStore.getCouriers().get(order.getDeliveryCourierId());
            if (courier != null && courier.getCurrentTasks() > 0) {
                courier.setCurrentTasks(courier.getCurrentTasks() - 1);
                courier.setUpdatedAt(LocalDateTime.now());
                dataStore.getCouriers().put(courier.getId(), courier);
            }
        }

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order redirectDelivery(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != Order.OrderStatus.DELIVERY_FAILED) {
            throw new RuntimeException("只有派送失败的订单才能重新派送");
        }

        if (order.getFailureAction() != Order.FailureAction.REDIRECT) {
            throw new RuntimeException("该订单不支持重新派送");
        }

        Site receiverSite = dataStore.getSites().get(order.getReceiverSiteId());
        if (receiverSite != null) {
            return assignDeliveryCourier(order, receiverSite.getId());
        }

        return order;
    }

    public Order cancelOrder(String orderId) {
        Order order = dataStore.getOrders().get(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() == Order.OrderStatus.IN_TRANSIT ||
            order.getStatus() == Order.OrderStatus.ARRIVED_AT_DESTINATION ||
            order.getStatus() == Order.OrderStatus.OUT_FOR_DELIVERY ||
            order.getStatus() == Order.OrderStatus.PICKED_UP) {
            throw new RuntimeException("已中转的订单不能直接取消，请联系客服");
        }

        if (order.getStatus() == Order.OrderStatus.SIGNED ||
            order.getStatus() == Order.OrderStatus.CANCELLED) {
            throw new RuntimeException("订单已签收或已取消");
        }

        if (order.getPickupCourierId() != null) {
            Courier courier = dataStore.getCouriers().get(order.getPickupCourierId());
            if (courier != null && courier.getCurrentTasks() > 0) {
                courier.setCurrentTasks(courier.getCurrentTasks() - 1);
                courier.setUpdatedAt(LocalDateTime.now());
                dataStore.getCouriers().put(courier.getId(), courier);
            }
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());

        order.getTrajectories().add(createTrajectoryRecord(order.getId(),
                order.getTrajectories().size() + 1,
                TrajectoryRecord.TrajectoryType.CANCELLED,
                "订单已取消",
                "用户"));

        order.setUpdatedAt(LocalDateTime.now());
        dataStore.getOrders().put(order.getId(), order);

        return order;
    }

    public Order getOrderById(String orderId) {
        return dataStore.getOrders().get(orderId);
    }

    public Order getOrderByNo(String orderNo) {
        return dataStore.getOrders().values().stream()
                .filter(o -> orderNo.equals(o.getOrderNo()))
                .findFirst()
                .orElse(null);
    }

    public List<Order> getAllOrders() {
        return new ArrayList<>(dataStore.getOrders().values());
    }

    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return dataStore.getOrders().values().stream()
                .filter(o -> status == o.getStatus())
                .collect(Collectors.toList());
    }

    public void processPendingAssignments() {
        List<Order> pendingOrders = getOrdersByStatus(Order.OrderStatus.PENDING_ASSIGNMENT);
        
        for (Order order : pendingOrders) {
            if (order.getSenderSiteId() != null) {
                Courier courier = courierService.findAvailableCourier(
                        order.getSenderSiteId(), order.getSenderArea());
                if (courier != null) {
                    assignPickupCourier(order, courier);
                }
            }
        }

        List<Order> waitingDeliveryOrders = getOrdersByStatus(Order.OrderStatus.WAITING_FOR_DELIVERY);
        
        for (Order order : waitingDeliveryOrders) {
            if (order.getReceiverSiteId() != null) {
                Courier courier = courierService.findAvailableCourier(
                        order.getReceiverSiteId(), order.getReceiverArea());
                if (courier != null) {
                    assignDeliveryCourier(order, order.getReceiverSiteId());
                }
            }
        }
    }

    private String generateOrderNo() {
        orderSequence++;
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String seqPart = String.format("%04d", orderSequence);
        return "WL" + datePart + seqPart;
    }

    private Site findSiteByArea(String area) {
        return dataStore.getSites().values().stream()
                .filter(s -> s.getCoverageAreas() != null && s.getCoverageAreas().contains(area))
                .findFirst()
                .orElse(null);
    }

    private List<String> splitPackages(Order order) {
        List<String> packageIds = new ArrayList<>();
        
        BigDecimal maxPackageWeight = new BigDecimal("20.0");
        BigDecimal weight = order.getWeight();
        
        if (weight.compareTo(maxPackageWeight) <= 0) {
            ShipmentPackage pkg = createPackage(order.getId(), weight, order.getVolume(), 1);
            packageIds.add(pkg.getId());
        } else {
            int packageCount = weight.divide(maxPackageWeight, 0, BigDecimal.ROUND_UP).intValue();
            BigDecimal perPackageWeight = weight.divide(new BigDecimal(packageCount), 2, BigDecimal.ROUND_HALF_UP);
            
            for (int i = 0; i < packageCount; i++) {
                BigDecimal pkgWeight = (i == packageCount - 1) 
                        ? weight.subtract(perPackageWeight.multiply(new BigDecimal(packageCount - 1)))
                        : perPackageWeight;
                BigDecimal pkgVolume = order.getVolume().divide(new BigDecimal(packageCount), 2, BigDecimal.ROUND_HALF_UP);
                
                ShipmentPackage pkg = createPackage(order.getId(), pkgWeight, pkgVolume, i + 1);
                packageIds.add(pkg.getId());
            }
        }
        
        return packageIds;
    }

    private ShipmentPackage createPackage(String orderId, BigDecimal weight, BigDecimal volume, int sequence) {
        ShipmentPackage pkg = new ShipmentPackage();
        pkg.setId(UUID.randomUUID().toString());
        pkg.setOrderId(orderId);
        pkg.setPackageNo("PKG" + System.currentTimeMillis() + String.format("%03d", sequence));
        pkg.setWeight(weight);
        pkg.setVolume(volume);
        pkg.setStatus(ShipmentPackage.PackageStatus.PENDING);
        pkg.setCreatedAt(LocalDateTime.now());
        pkg.setUpdatedAt(LocalDateTime.now());
        
        dataStore.getPackages().put(pkg.getId(), pkg);
        return pkg;
    }

    private TrajectoryRecord createTrajectoryRecord(String orderId, int sequence,
            TrajectoryRecord.TrajectoryType type, String description, String operator) {
        TrajectoryRecord record = new TrajectoryRecord();
        record.setId(UUID.randomUUID().toString());
        record.setOrderId(orderId);
        record.setSequence(sequence);
        record.setType(type);
        record.setDescription(description);
        record.setTime(LocalDateTime.now());
        record.setOperator(operator);
        return record;
    }
}
