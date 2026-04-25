package com.logistics.store;

import com.logistics.entity.*;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DataStore {
    private final Map<String, Site> sites = new ConcurrentHashMap<>();
    private final Map<String, Courier> couriers = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, ShipmentPackage> packages = new ConcurrentHashMap<>();
    
    private final List<String> areas = Arrays.asList(
            "东城区", "西城区", "朝阳区", "海淀区", "丰台区", "石景山区",
            "天河区", "海珠区", "越秀区", "荔湾区", "白云区", "黄埔区",
            "浦东新区", "黄浦区", "徐汇区", "静安区", "长宁区", "普陀区",
            "南山区", "福田区", "罗湖区", "宝安区", "龙华区", "龙岗区"
    );

    @PostConstruct
    public void init() {
        initSites();
        initCouriers();
    }

    private void initSites() {
        Site beijingHub = new Site(
                UUID.randomUUID().toString(),
                "北京中转中心",
                "BJ-HUB",
                Arrays.asList("东城区", "西城区", "朝阳区", "海淀区", "丰台区", "石景山区"),
                null,
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(beijingHub.getId(), beijingHub);

        Site shanghaiHub = new Site(
                UUID.randomUUID().toString(),
                "上海中转中心",
                "SH-HUB",
                Arrays.asList("浦东新区", "黄浦区", "徐汇区", "静安区", "长宁区", "普陀区"),
                null,
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(shanghaiHub.getId(), shanghaiHub);

        Site guangzhouHub = new Site(
                UUID.randomUUID().toString(),
                "广州中转中心",
                "GZ-HUB",
                Arrays.asList("天河区", "海珠区", "越秀区", "荔湾区", "白云区", "黄埔区"),
                null,
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(guangzhouHub.getId(), guangzhouHub);

        Site shenzhenHub = new Site(
                UUID.randomUUID().toString(),
                "深圳中转中心",
                "SZ-HUB",
                Arrays.asList("南山区", "福田区", "罗湖区", "宝安区", "龙华区", "龙岗区"),
                null,
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(shenzhenHub.getId(), shenzhenHub);

        Site beijingChaoyang = new Site(
                UUID.randomUUID().toString(),
                "北京朝阳站点",
                "BJ-CY",
                Arrays.asList("朝阳区"),
                beijingHub.getId(),
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(beijingChaoyang.getId(), beijingChaoyang);

        Site beijingHaidian = new Site(
                UUID.randomUUID().toString(),
                "北京海淀站点",
                "BJ-HD",
                Arrays.asList("海淀区"),
                beijingHub.getId(),
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(beijingHaidian.getId(), beijingHaidian);

        Site shanghaiPudong = new Site(
                UUID.randomUUID().toString(),
                "上海浦东站点",
                "SH-PD",
                Arrays.asList("浦东新区"),
                shanghaiHub.getId(),
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(shanghaiPudong.getId(), shanghaiPudong);

        Site guangzhouTianhe = new Site(
                UUID.randomUUID().toString(),
                "广州天河站点",
                "GZ-TH",
                Arrays.asList("天河区"),
                guangzhouHub.getId(),
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(guangzhouTianhe.getId(), guangzhouTianhe);

        Site shenzhenNanshan = new Site(
                UUID.randomUUID().toString(),
                "深圳南山站点",
                "SZ-NS",
                Arrays.asList("南山区", "福田区"),
                shenzhenHub.getId(),
                Site.SiteStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        sites.put(shenzhenNanshan.getId(), shenzhenNanshan);
    }

    private void initCouriers() {
        List<Site> siteList = new ArrayList<>(sites.values());
        
        for (Site site : siteList) {
            if (site.getParentHubId() == null) continue;

            Courier courier1 = new Courier(
                    UUID.randomUUID().toString(),
                    "张" + site.getName().substring(2, 4) + "A",
                    "138" + String.format("%08d", new Random().nextInt(100000000)),
                    site.getId(),
                    site.getCoverageAreas(),
                    Courier.Shift.MORNING,
                    10,
                    0,
                    Courier.CourierStatus.ACTIVE,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            couriers.put(courier1.getId(), courier1);

            Courier courier2 = new Courier(
                    UUID.randomUUID().toString(),
                    "李" + site.getName().substring(2, 4) + "B",
                    "139" + String.format("%08d", new Random().nextInt(100000000)),
                    site.getId(),
                    site.getCoverageAreas(),
                    Courier.Shift.AFTERNOON,
                    8,
                    0,
                    Courier.CourierStatus.ACTIVE,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            couriers.put(courier2.getId(), courier2);

            Courier courier3 = new Courier(
                    UUID.randomUUID().toString(),
                    "王" + site.getName().substring(2, 4) + "C",
                    "137" + String.format("%08d", new Random().nextInt(100000000)),
                    site.getId(),
                    site.getCoverageAreas(),
                    Courier.Shift.ALL_DAY,
                    15,
                    0,
                    Courier.CourierStatus.ACTIVE,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            couriers.put(courier3.getId(), courier3);
        }
    }

    public Map<String, Site> getSites() {
        return sites;
    }

    public Map<String, Courier> getCouriers() {
        return couriers;
    }

    public Map<String, Order> getOrders() {
        return orders;
    }

    public Map<String, ShipmentPackage> getPackages() {
        return packages;
    }

    public List<String> getAreas() {
        return areas;
    }
}
