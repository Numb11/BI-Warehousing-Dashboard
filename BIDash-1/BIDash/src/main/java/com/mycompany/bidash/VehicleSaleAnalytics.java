
package com.mycompany.bidash;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class VehicleSaleAnalytics {
    private final List<VehicleSaleData> dataList;
    
    public VehicleSaleAnalytics(List<VehicleSaleData> data){
            this.dataList = data;
    }
    
    protected int getRecentYear(){
        int recentYear = dataList
                .stream()
                .mapToInt(VehicleSaleData::getYear)
                .max()
                .orElse(0);
        return recentYear;
    }
    
    protected int getRecentQuarter(){
        int recentQuarter = dataList
                .stream()
                .mapToInt(VehicleSaleData::getQuarter)
                .max()
                .orElse(0);
        return recentQuarter;
    }
    
    protected int calculateNetSalesQuarter(int quarter){
        int saleQuantity = dataList
                .stream()
                .filter(s -> s.getQuarter() == quarter)
                .mapToInt(VehicleSaleData::getQuarter)
                .sum();
        return saleQuantity;
    }
    protected int calculateNetSalesYear(int year){
        int saleQuantity = dataList
                .stream()
                .filter(s -> s.getYear() == year)
                .mapToInt(VehicleSaleData::getQuantity)
                .sum();
        return saleQuantity;
      
        }
    
    protected double percentageDiff(int value1, int value2){
            return (double) (value1 - value2) / ((value1 + value2) / 2)*100;
        }
    
    protected String getTopRegion(Predicate<VehicleSaleData> filter) {
                 Map<String, Integer> regionSales = dataList
                .stream()
                .filter(filter)
                .collect(Collectors.groupingBy(
                        VehicleSaleData::getRegion,
                        Collectors.summingInt(VehicleSaleData::getQuantity)
                ));
        Map.Entry<String, Integer> topRegion = regionSales.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null); 
        String topRegionValue = topRegion.getKey();
        
        return topRegionValue;
    
    
    }
    
    protected String getTopSellingModel(Predicate<VehicleSaleData> filter)
    {
        Map<String, Integer> modelSales = dataList
                .stream()
                .filter(filter)
                .collect(Collectors.groupingBy(
                        VehicleSaleData::getVehicleModel,
                        Collectors.summingInt(VehicleSaleData::getQuantity)
                ));
        Map.Entry<String, Integer> topModel = modelSales.entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .orElse(null); 
        String topVehicleModel = topModel.getKey();
        
        return topVehicleModel;
    }  
    
}
