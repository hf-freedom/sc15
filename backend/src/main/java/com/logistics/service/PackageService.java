package com.logistics.service;

import com.logistics.entity.ShipmentPackage;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PackageService {

    @Autowired
    private DataStore dataStore;

    public List<ShipmentPackage> getAllPackages() {
        return new ArrayList<>(dataStore.getPackages().values());
    }

    public ShipmentPackage getPackageById(String id) {
        return dataStore.getPackages().get(id);
    }

    public ShipmentPackage getPackageByNo(String packageNo) {
        return dataStore.getPackages().values().stream()
                .filter(p -> packageNo.equals(p.getPackageNo()))
                .findFirst()
                .orElse(null);
    }

    public List<ShipmentPackage> getPackagesByOrderId(String orderId) {
        return dataStore.getPackages().values().stream()
                .filter(p -> orderId.equals(p.getOrderId()))
                .collect(Collectors.toList());
    }

    public ShipmentPackage updatePackageStatus(String id, ShipmentPackage.PackageStatus status) {
        ShipmentPackage pkg = dataStore.getPackages().get(id);
        if (pkg == null) {
            return null;
        }
        pkg.setStatus(status);
        pkg.setUpdatedAt(LocalDateTime.now());
        dataStore.getPackages().put(pkg.getId(), pkg);
        return pkg;
    }
}
