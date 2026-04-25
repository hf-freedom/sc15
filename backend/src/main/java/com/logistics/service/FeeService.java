package com.logistics.service;

import com.logistics.dto.FeeCalculateRequest;
import com.logistics.dto.FeeCalculateResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

@Service
public class FeeService {
    
    private static final BigDecimal BASE_WEIGHT = new BigDecimal("1.0");
    private static final BigDecimal BASE_WEIGHT_FEE = new BigDecimal("12.0");
    private static final BigDecimal ADDITIONAL_WEIGHT_FEE = new BigDecimal("6.0");
    
    private static final BigDecimal SAME_CITY_FEE = new BigDecimal("5.0");
    private static final BigDecimal SAME_PROVINCE_FEE = new BigDecimal("10.0");
    private static final BigDecimal DIFFERENT_PROVINCE_FEE = new BigDecimal("20.0");
    
    private static final BigDecimal URGENT_RATE = new BigDecimal("1.5");
    private static final BigDecimal INSURED_RATE = new BigDecimal("0.005");
    private static final BigDecimal MIN_INSURED_FEE = new BigDecimal("2.0");

    private final Map<String, String> areaCityMap = new HashMap<>();

    public FeeService() {
        areaCityMap.put("东城区", "北京");
        areaCityMap.put("西城区", "北京");
        areaCityMap.put("朝阳区", "北京");
        areaCityMap.put("海淀区", "北京");
        areaCityMap.put("丰台区", "北京");
        areaCityMap.put("石景山区", "北京");
        
        areaCityMap.put("浦东新区", "上海");
        areaCityMap.put("黄浦区", "上海");
        areaCityMap.put("徐汇区", "上海");
        areaCityMap.put("静安区", "上海");
        areaCityMap.put("长宁区", "上海");
        areaCityMap.put("普陀区", "上海");
        
        areaCityMap.put("天河区", "广州");
        areaCityMap.put("海珠区", "广州");
        areaCityMap.put("越秀区", "广州");
        areaCityMap.put("荔湾区", "广州");
        areaCityMap.put("白云区", "广州");
        areaCityMap.put("黄埔区", "广州");
        
        areaCityMap.put("南山区", "深圳");
        areaCityMap.put("福田区", "深圳");
        areaCityMap.put("罗湖区", "深圳");
        areaCityMap.put("宝安区", "深圳");
        areaCityMap.put("龙华区", "深圳");
        areaCityMap.put("龙岗区", "深圳");
    }

    public FeeCalculateResponse calculateFee(FeeCalculateRequest request) {
        BigDecimal weightFee = calculateWeightFee(request.getWeight());
        BigDecimal distanceFee = calculateDistanceFee(request.getSenderArea(), request.getReceiverArea());
        BigDecimal urgentFee = BigDecimal.ZERO;
        BigDecimal insuredFee = BigDecimal.ZERO;

        BigDecimal baseTotal = weightFee.add(distanceFee);

        if (Boolean.TRUE.equals(request.getUrgent())) {
            urgentFee = baseTotal.multiply(URGENT_RATE.subtract(BigDecimal.ONE));
        }

        if (Boolean.TRUE.equals(request.getInsured()) && 
            request.getInsuredAmount() != null && 
            request.getInsuredAmount().compareTo(BigDecimal.ZERO) > 0) {
            insuredFee = request.getInsuredAmount().multiply(INSURED_RATE);
            if (insuredFee.compareTo(MIN_INSURED_FEE) < 0) {
                insuredFee = MIN_INSURED_FEE;
            }
        }

        BigDecimal totalFee = baseTotal.add(urgentFee).add(insuredFee);

        FeeCalculateResponse response = new FeeCalculateResponse();
        response.setTotalFee(totalFee.setScale(2, RoundingMode.HALF_UP));
        response.setWeightFee(weightFee.setScale(2, RoundingMode.HALF_UP));
        response.setDistanceFee(distanceFee.setScale(2, RoundingMode.HALF_UP));
        response.setUrgentFee(urgentFee.setScale(2, RoundingMode.HALF_UP));
        response.setInsuredFee(insuredFee.setScale(2, RoundingMode.HALF_UP));
        response.setMessage("费用计算成功");

        return response;
    }

    private BigDecimal calculateWeightFee(BigDecimal weight) {
        if (weight == null || weight.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        if (weight.compareTo(BASE_WEIGHT) <= 0) {
            return BASE_WEIGHT_FEE;
        }

        BigDecimal additionalWeight = weight.subtract(BASE_WEIGHT);
        BigDecimal roundedAdditional = additionalWeight.setScale(0, RoundingMode.UP);
        
        return BASE_WEIGHT_FEE.add(roundedAdditional.multiply(ADDITIONAL_WEIGHT_FEE));
    }

    private BigDecimal calculateDistanceFee(String senderArea, String receiverArea) {
        if (senderArea == null || receiverArea == null || senderArea.isEmpty() || receiverArea.isEmpty()) {
            return SAME_PROVINCE_FEE;
        }

        String senderCity = areaCityMap.get(senderArea);
        String receiverCity = areaCityMap.get(receiverArea);

        if (senderCity == null || receiverCity == null) {
            return SAME_PROVINCE_FEE;
        }

        if (senderArea.equals(receiverArea)) {
            return SAME_CITY_FEE;
        }

        if (senderCity.equals(receiverCity)) {
            return SAME_CITY_FEE;
        }

        if (isSameProvince(senderCity, receiverCity)) {
            return SAME_PROVINCE_FEE;
        }

        return DIFFERENT_PROVINCE_FEE;
    }

    private boolean isSameProvince(String city1, String city2) {
        Map<String, String> cityProvinceMap = new HashMap<>();
        cityProvinceMap.put("北京", "北京");
        cityProvinceMap.put("上海", "上海");
        cityProvinceMap.put("广州", "广东");
        cityProvinceMap.put("深圳", "广东");

        String province1 = cityProvinceMap.get(city1);
        String province2 = cityProvinceMap.get(city2);

        return province1 != null && province2 != null && province1.equals(province2);
    }
}
