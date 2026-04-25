package com.logistics.service;

import com.logistics.entity.Courier;
import com.logistics.entity.Order;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourierService {

    @Autowired
    private DataStore dataStore;

    public Courier findAvailableCourier(String siteId, String area) {
        return dataStore.getCouriers().values().stream()
                .filter(c -> siteId.equals(c.getSiteId()))
                .filter(c -> c.getStatus() == Courier.CourierStatus.ACTIVE)
                .filter(c -> c.canAcceptTask())
                .filter(c -> c.getAssignedAreas() != null && c.getAssignedAreas().contains(area))
                .min(Comparator.comparingInt(Courier::getCurrentTasks))
                .orElse(null);
    }

    public Courier getCourierById(String courierId) {
        return dataStore.getCouriers().get(courierId);
    }

    public List<Courier> getCouriersBySite(String siteId) {
        return dataStore.getCouriers().values().stream()
                .filter(c -> siteId.equals(c.getSiteId()))
                .collect(Collectors.toList());
    }

    public List<Courier> getAllCouriers() {
        return new ArrayList<>(dataStore.getCouriers().values());
    }

    public void updateCourierTaskCount(String courierId, int delta) {
        Courier courier = dataStore.getCouriers().get(courierId);
        if (courier == null) {
            return;
        }

        int newCount = courier.getCurrentTasks() + delta;
        if (newCount < 0) {
            newCount = 0;
        }
        if (newCount > courier.getMaxTasks()) {
            newCount = courier.getMaxTasks();
        }

        courier.setCurrentTasks(newCount);
        dataStore.getCouriers().put(courierId, courier);
    }

    public List<Courier> findAllAvailableCouriers() {
        return dataStore.getCouriers().values().stream()
                .filter(c -> c.getStatus() == Courier.CourierStatus.ACTIVE)
                .filter(c -> c.canAcceptTask())
                .collect(Collectors.toList());
    }
}
