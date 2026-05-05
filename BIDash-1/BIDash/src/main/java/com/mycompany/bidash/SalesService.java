package com.mycompany.bidash;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.net.URI;
import javafx.concurrent.Service;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Task;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.ArrayList;


/**
 *
 * @author joely
 */
public class SalesService extends Service<List<VehicleSaleData>> {
   
    private StringProperty addressURL = new SimpleStringProperty();
    
    public final void setAddressURL(String addressURL) {
     this.addressURL.set(addressURL);
    }
    public final String getAddressURL() {
     return this.addressURL.get();
    }
    
    @Override
    protected Task<List<VehicleSaleData>> createTask() {
        return new Task<List<VehicleSaleData>>() {
            private HttpClient httpClient;
            private HttpRequest httpRequest;
            private HttpResponse<String>httpResponse;
            private String json;
            
            
            @Override
            protected List<VehicleSaleData> call() throws Exception {
                try{
                    updateMessage("Client Initialising");
                    this.httpClient = HttpClient.newHttpClient();
                    this.httpRequest = HttpRequest.newBuilder()
                            .uri(URI.create(SalesService.this.getAddressURL()))
                            .headers("Accept", "application/json", "Content-Type", "application/json")
                            .build();
   
                    updateMessage("Sales data downloading");
                    httpResponse = this.httpClient.send(httpRequest, BodyHandlers.ofString());
                    
                    updateMessage("Parsing JSON response");
                    Gson gson = new Gson();
                    List<VehicleSaleData> sales = gson.fromJson(
                            httpResponse.body(),
                            new TypeToken<ArrayList<VehicleSaleData>>(){}.getType()
                            
                    );
                    
                    try(Writer writer = new FileWriter ("sales_cache.json")){
                        new Gson().toJson(sales, writer);
                        
                    
                    } catch (IOException e) {
                        System.out.println("Cache save failed");
                    }
                    
                    updateMessage("Data downlaoded and parsed");
                    return sales;
                } catch (Exception e) {
                    System.out.println("Somethiong went wrrng during parsing/cache downloading");
                    System.out.println("Attempting to load from cache");
                    Type listType = new TypeToken<ArrayList<VehicleSaleData>>(){}.getType();
                    try (Reader reader = new FileReader("sales_cache.json")){
                        List<VehicleSaleData> backupData = new Gson().fromJson(reader, listType);
                    System.out.println("Bakcup found");
                    updateMessage("Loaded from backup");
                    return backupData;
                    
                    } catch(Exception event){
                        throw new RuntimeException("Error ecountered, no connection or backup available: " + event.getMessage());
                    }
                
                }
            }};}}