package com.mycompany.bidash;

import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;

import javafx.scene.control.TableView;
import javafx.scene.control.Button;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TextField;
import javafx.scene.chart.PieChart;
import javafx.scene.control.ComboBox;
import javafx.scene.chart.LineChart;
import javafx.scene.control.Alert;
import javafx.scene.control.SplitPane;
import javafx.util.Duration;

public class PrimaryController implements Initializable {
    @FXML
    private SplitPane root;
    
    @FXML
    private LineChart projectionGraph;
    
    @FXML
    private TextField inputQuarterlyChange;
    
    @FXML
    private TextField inputQuarterPeriod;
    
    @FXML
    private Button updateProjectionButton;
    
    @FXML
    private PieChart modelSalesPie;
       
    @FXML
    private ComboBox<String> regionalPieCombo;
   
    
    @FXML
    private TableView<VehicleSaleData> salesTable;
    
    @FXML
    private TableColumn<VehicleSaleData, Integer> colQuantity;
    
    @FXML
    private TableColumn<VehicleSaleData, String> colModel;
    
    @FXML
    private TableColumn<VehicleSaleData, Integer> colYear;
    
    @FXML
    private TableColumn<VehicleSaleData, String> colRegion;
    
    @FXML
    private TableColumn<VehicleSaleData, String> colQuarter;
    
    @FXML
    private Button refreshBtn;
    
    @FXML
    private TextField textYearInput;
    
    @FXML
    private Label netSalesLabel;
    
    @FXML
    private Label percentageChangeLabel;
    
   @FXML
   private Label loadingLabel;
    
    @FXML
    private Label topModelLabel;
    
    @FXML
    private Label topRegionLabel;
    
    @FXML
    private BarChart salesBarChart;
    
    private int recentYear;
    private int recentQuarter;
    private SalesService service;
    private List<VehicleSaleData> dataList;
    private VehicleSaleAnalytics analytics;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       root.disableProperty();
       service = new SalesService();
       service.setAddressURL("https://webteach.ljmu.ac.uk/DashService/SGetSales");
       
       if (refreshBtn != null){
           loadingLabel.setVisible(true);
           root.setDisable(true);    
       }
       service.setOnFailed(e -> {
           loadingLabel.setVisible(true);
           root.setDisable(true);
           loadingLabel.setText("Connection Failed, retrying in 5 seconds");
           
           System.out.println("RESTARTING SERVICE, in 5 seconds");
           PauseTransition pause = new PauseTransition(Duration.seconds(5));
           pause.setOnFinished (event -> {
               service.restart();
           
           });
           pause.play();
       });
       
       service.setOnSucceeded(e -> {
           
           if (service.getMessage().equals("Loaded from backup")){
               Alert alert = new Alert(Alert.AlertType.WARNING);
               alert.setContentText("Unable to connect, data loaded from backup, refresh to retry");
               alert.showAndWait();
           }
           
           
           root.setDisable(false);
           loadingLabel.setVisible(false);
           loadingLabel.setText("Loading...");
           this.dataList = service.getValue();
           ObservableList<VehicleSaleData> tableData= FXCollections.observableArrayList(dataList);
           this.analytics = new VehicleSaleAnalytics(this.dataList);
           this.updateSalesTable();
           this.recentYear = analytics.getRecentYear();
           this.recentQuarter = analytics.getRecentQuarter();
           
           this.setPieRegionItems();
           salesTable.setItems(tableData);
           this.updateYearlyNetSales();
           this.updateTopModelYearly();
           this.updateTopRegionYearly();
           this.updateBarChartAll();
           this.updatePieChart();
           this.updateProjectionGraph();
           
       
       
       
       });
       

       service.start();
       
      }
    
    
    
    
    private void setPieRegionItems(){
        List<String> regions = dataList.stream()
                .map(VehicleSaleData::getRegion)
                .distinct()
                .collect(Collectors.toList());
        regions.add(0, "All regions");
        regionalPieCombo.setItems(FXCollections.observableArrayList(regions));
        regionalPieCombo.getSelectionModel().selectFirst();
    }
    
   private void updateSalesTable(){
       colModel.setCellValueFactory(new PropertyValueFactory<>("vehicleModel"));
       colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
       colYear.setCellValueFactory(new PropertyValueFactory<>("year"));
       colRegion.setCellValueFactory(new PropertyValueFactory<>("region"));
       colQuarter.setCellValueFactory(new PropertyValueFactory<>("quarter"));
   }
    
    
    @FXML
    private void refresh() { 
        salesTable.getItems().clear();
        loadingLabel.setVisible(true);
        root.setDisable(true);    
        service.restart();
        
    }
    
 
    
    
    private void updateBarChartAll(){
        salesBarChart.getData().clear();
        Map<String, Integer> regionSales = dataList
                .stream()
                .collect(Collectors.groupingBy(
                        VehicleSaleData::getRegion,
                        Collectors.summingInt(VehicleSaleData::getQuantity)
                ));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Regional Sales");
        regionSales.entrySet().stream()
                .sorted((a,b)->b.getValue().compareTo(a.getValue()))
                .limit(20)
                .forEach(entry->{
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                
                });
        salesBarChart.getData().add(series);
    
    
    
    
    }
    
    private void updateBarChartYear(int year){
        salesBarChart.getData().clear();
        Map<String, Integer> regionSales = dataList
                .stream()
                .filter((s -> s.getYear() == year))
                .collect(Collectors.groupingBy(
                        VehicleSaleData::getRegion,
                        Collectors.summingInt(VehicleSaleData::getQuantity)
                ));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Regional Sales");
        regionSales.entrySet().stream()
                .sorted((a,b)->b.getValue().compareTo(a.getValue()))
                .limit(20)
                .forEach(entry->{
                    series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                
                });
        salesBarChart.getData().add(series);
    
    
    
    
    }

    
    @FXML
    private void updateYearlyNetSales(){
        
        int pastYear = this.recentYear - 1;
        
        int recentYearSales = analytics.calculateNetSalesYear(this.recentYear);
        int pastYearSales = analytics.calculateNetSalesYear(pastYear);
        
        double yearPercentageDiff = analytics.percentageDiff(recentYearSales, pastYearSales);
        
        System.out.println(yearPercentageDiff);
        
        if (yearPercentageDiff >= 0){
            percentageChangeLabel.setStyle("-fx-text-fill: green;");
        
        } else{
            percentageChangeLabel.setStyle("-fx-text-fill: red;");
    
    }
        
        percentageChangeLabel.setText(String.format("%+.2f%%",yearPercentageDiff));
        netSalesLabel.setText(String.format("%d", recentYearSales));
        
    }
    @FXML
    private void updateTopModelQuarterly(){
        String topModel = String.format(analytics.getTopSellingModel(s -> s.getQuarter()== this.recentQuarter));
        topModelLabel.setText(topModel);

    }
    
    @FXML
    private void updateTopModelYearly(){
        String topModel = String.format(analytics.getTopSellingModel(s -> s.getYear() == this.recentYear));
        topModelLabel.setText(topModel);
    }
    
    @FXML
    private void updateQuarterlySales(){
        int pastQuarter = this.recentQuarter - 1;
        
        int recentQuarterSales = analytics.calculateNetSalesQuarter(this.recentQuarter);
        int pastQuarterSales = analytics.calculateNetSalesQuarter(pastQuarter);
        
        double quarterPercentageDiff = analytics.percentageDiff(recentQuarterSales, pastQuarterSales);
        

        
        
        if (quarterPercentageDiff >= 0){
            percentageChangeLabel.setStyle("-fx-text-fill: green;");
            
        } else{
            percentageChangeLabel.setStyle("-fx-text-fill: red;");
    
    }
        
        percentageChangeLabel.setText(String.format("%+.2f%%",quarterPercentageDiff));
        netSalesLabel.setText(String.format("%d", recentQuarterSales));
        
    }
    
    @FXML
    private void updateTopRegionYearly(){
        String topRegion = analytics.getTopRegion(s -> s.getYear() == this.recentYear);
        topRegionLabel.setText(topRegion); 

    }
    
    @FXML
    private void updateTopRegionQuarter(){
        String topRegion = analytics.getTopRegion(s -> s.getQuarter() == this.recentQuarter);
        topRegionLabel.setText(topRegion); 

    }
    
    @FXML
    private void updateBarChartButton(){
        String year = textYearInput.getText();
        if (year.matches("\\d{4}")){
               
             this.updateBarChartYear(Integer.parseInt(year));
         
        }else{
            this.updateBarChartAll();
         
         
         }
    
    
    
    
    }
    
    @FXML
    private void updatePieChart(){
        modelSalesPie.getData().clear();
        var stream = dataList.stream();
        final String selectedRegion = regionalPieCombo.getValue();
        System.out.println(selectedRegion);
        if (!(selectedRegion == "All regions")) {
            stream = stream.filter(s-> s.getRegion().equals(selectedRegion));
        }
        Map<String, Integer> modelCounts = stream
                .collect(Collectors.groupingBy(
                        VehicleSaleData::getVehicleModel,
                        Collectors.summingInt(VehicleSaleData::getQuantity)
                        
                        ));
                
        modelSalesPie.setTitle("Model sales");
        
        modelCounts.entrySet().stream()
                .sorted((a,b) -> b.getValue().compareTo(a.getValue()))
                .forEach(entry -> {
                    PieChart.Data slice = new PieChart.Data(entry.getKey(), entry.getValue());
                    modelSalesPie.getData().add(slice);
                
                });
                
                
    }
    
    @FXML
    private void updateProjectionGraph(){
        
        int pastQuarter = this.recentQuarter - 1;
        int recentQuarterSales = analytics.calculateNetSalesQuarter(this.recentQuarter);
        int pastQuarterSales = analytics.calculateNetSalesQuarter(pastQuarter);
        double quarterPercentageDiff = analytics.percentageDiff(recentQuarterSales, pastQuarterSales);
        
        String inputPercentageChangeVal = inputQuarterlyChange.getText();   
        String inputQuarterPeriodVal = inputQuarterPeriod.getText();
        
        
        if (!(inputQuarterPeriodVal.matches("\\d+"))||!(inputPercentageChangeVal.matches("-?\\d+(\\.\\d+)?"))){
        
            inputQuarterlyChange.setText(Double.toString(quarterPercentageDiff));
            inputQuarterPeriod.setText(("4"));
        
    }
        double inputPercentageChangeIntVal = Double.parseDouble(inputQuarterlyChange.getText());
        int inputQuarterPeriodIntVal = Integer.parseInt(inputQuarterPeriod.getText());
        
        projectionGraph.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Projected Sales");

        
        double percentIncreaseValue = inputPercentageChangeIntVal / 100 + 1;
        int year = this.recentYear;
        int calculatedNetSale = recentQuarterSales;
        for (int quarter = recentQuarter; quarter <= inputQuarterPeriodIntVal + this.recentQuarter; quarter++){
            
            series.getData().add(new XYChart.Data<>("Q" + quarter + " " + year,calculatedNetSale));
            
            calculatedNetSale = (int) (calculatedNetSale * percentIncreaseValue); 
            
            if (quarter % 4 == 0){
                year = (year + (quarter/4));
                
            }
            
            
        
        }
         projectionGraph.getData().add(series);
    }
}