/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bidash;
import com.google.gson.annotations.SerializedName;

/**
 *
 * @author joely
 */
public class VehicleSaleData {
        @SerializedName("Year")
        private int year;
        @SerializedName("QTR")
        private int quarter;
        @SerializedName("Region")
        private String region;
        @SerializedName("Vehicle")
        private String vehicleModel;
        @SerializedName("Quantity")
        private int quantity;

    public VehicleSaleData(){

    }

    public VehicleSaleData(int year, int quarter, String region, String vehicleModel, int quantity){
        this.year = year;
        this.quarter = quarter;  
        this.region = region;
        this.vehicleModel= vehicleModel;
        this.quantity = quantity;
    }
    
    
    
    @Override
    public String toString(){
        return String.format("%s %s %s %s %s", ("Model:" + vehicleModel),("Sold: "  + quantity),("Quarter: " + quarter), ("Year: " + year), ("Region: " + region));
    }
    
    

    public int getQuantity() {
        return quantity;
    }
    public int getYear() {
        return year;
    }
    public String getRegion() {
        return region;
    }
    public int getQuarter() {
        return quarter;
    }
    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setQuarter(int quarter) {
        this.quarter = quarter;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }}

