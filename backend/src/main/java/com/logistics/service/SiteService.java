package com.logistics.service;

import com.logistics.entity.Site;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class SiteService {

    @Autowired
    private DataStore dataStore;

    public List<Site> getAllSites() {
        return new ArrayList<>(dataStore.getSites().values());
    }

    public Site getSiteById(String id) {
        return dataStore.getSites().get(id);
    }

    public Site getSiteByArea(String area) {
        return dataStore.getSites().values().stream()
                .filter(s -> s.getCoverageAreas() != null && s.getCoverageAreas().contains(area))
                .findFirst()
                .orElse(null);
    }

    public Site createSite(Site site) {
        site.setId(UUID.randomUUID().toString());
        site.setStatus(Site.SiteStatus.ACTIVE);
        site.setCreatedAt(LocalDateTime.now());
        site.setUpdatedAt(LocalDateTime.now());
        dataStore.getSites().put(site.getId(), site);
        return site;
    }

    public Site updateSite(String id, Site site) {
        Site existing = dataStore.getSites().get(id);
        if (existing == null) {
            return null;
        }
        
        if (site.getName() != null) existing.setName(site.getName());
        if (site.getCode() != null) existing.setCode(site.getCode());
        if (site.getCoverageAreas() != null) existing.setCoverageAreas(site.getCoverageAreas());
        if (site.getParentHubId() != null) existing.setParentHubId(site.getParentHubId());
        if (site.getStatus() != null) existing.setStatus(site.getStatus());
        existing.setUpdatedAt(LocalDateTime.now());
        
        dataStore.getSites().put(existing.getId(), existing);
        return existing;
    }

    public boolean deleteSite(String id) {
        if (!dataStore.getSites().containsKey(id)) {
            return false;
        }
        dataStore.getSites().remove(id);
        return true;
    }

    public List<Site> getHubs() {
        return dataStore.getSites().values().stream()
                .filter(s -> s.getParentHubId() == null)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Site> getSubSites(String hubId) {
        return dataStore.getSites().values().stream()
                .filter(s -> hubId.equals(s.getParentHubId()))
                .collect(java.util.stream.Collectors.toList());
    }
}
