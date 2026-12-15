package com.cafe.Controllers;

import com.cafe.Repositories.UserRepository;
import com.cafe.Users.*;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import com.cafe.Controllers.PrimaryController;
import javafx.scene.control.Label;

import java.io.IOException;

import static com.cafe.Controllers.AppData.*;
import static com.cafe.Users.Customer.getGlobalId;


public class AccountCreationController extends PrimaryController{

    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField1;
    @FXML
    private TextField phoneNoField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    public void submitSignup(ActionEvent e) throws Exception{
        String fname = firstNameField.getText();// these extract the information once the submit button is clicked
        String lname = lastNameField1.getText();
        String phoneno= phoneNoField.getText();
        String pass = passwordField.getText();
        UserRepository userRepository=new UserRepository();
        if(userRepository.phoneExists(phoneno)==true){

        }

        boolean found=false;
        for(int i = 0;i< customer.size();i++){
            if((customer.get(i).getFirstName().equals(fname))&&(customer.get(i).getLastName().equals(lname))){
                found = true;
            }

            if(customer.get(i).getPhone().equals(phoneno)){
                found = true;
            }

            /* quick explanation of the method chaining above: get(i) is the equivalent of customer [i]
            but since we are using arraylists we have to use get() instead
            equals() is the comparator for strings
             */
        }
        if(found){
            errorLabel.setVisible(true);
        }else{
            int index = Customer.getGlobalId();
            customer.add(new Customer(fname,lname,phoneno,pass));// creates a new user and adds it to the list

            AppData.currentuser = customer.get(index);
            User currentuser = AppData.currentuser;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerDashboard.fxml"));
            root = loader.load();


            CustomerController controller = loader.getController();// this is like importing a class into another class and now we have access to its methods
            controller.displayName(currentuser.getFirstName());

            stage = (Stage)((Node)e.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        }

    }
    public void signUpCustomer(ActionEvent e) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/signUpAsCustomer.fxml"));
        switchScene(e,loader);
    }
    public void signInEmployee(ActionEvent e) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/employeeSelection.fxml"));
        switchScene(e,loader);
    }
    public void selectCashier(ActionEvent e) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/loginAsCashier.fxml"));
        switchScene(e,loader);
    }
    public void selectAdmin(ActionEvent e) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/loginAsAdmin.fxml"));
        switchScene(e,loader);
    }

    public void loginCustomer(ActionEvent e) throws Exception{
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/loginAsCustomer.fxml"));
        switchScene(e,loader);
    }

    public void submitlogin(ActionEvent e) throws IOException {
        String phoneno= phoneNoField.getText();
        String pass = passwordField.getText();
        int index=0;
        boolean found=false;

        for(int i =0;i< customer.size();i++){
            if(customer.get(i).getPhone().equals(phoneno) && customer.get(i).getPassword().equals(pass) ){
                found = true;
                index = i;
            }
        }

        if(found){
            AppData.currentuser = customer.get(index);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/CustomerDashboard.fxml"));
            root = loader.load();


            CustomerController controller = loader.getController();// this is like importing a class into another class and now we have access to its methods
            controller.displayName(AppData.currentuser.getFirstName());

            stage = (Stage)((Node)e.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        }else{
            errorLabel.setVisible(true);
        }
    }

    public void loginCashier(ActionEvent e) throws IOException {
        String phoneno= phoneNoField.getText();
        String pass = passwordField.getText();
        int index=0;
        boolean found=false;

        for(int i =0;i< cashier.size();i++){
            if(cashier.get(i).getPhone().equals(phoneno) && cashier.get(i).getPassword().equals(pass) ){
                found = true;
                index = i;
            }
        }

        if(found){
            AppData.currentuser = cashier.get(index);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/cashierDashboard.fxml"));
            root = loader.load();


            CashierController controller = loader.getController();// this is like importing a class into another class and now we have access to its methods
            controller.displayName(AppData.currentuser.getFirstName());

            stage = (Stage)((Node)e.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        }else{
            errorLabel.setVisible(true);
        }
    }

    public void loginAdmin(ActionEvent e) throws IOException {
        String phoneno= phoneNoField.getText();
        String pass = passwordField.getText();
        int index=0;
        boolean found=false;

        for(int i =0;i< admin.size();i++){
            if(admin.get(i).getPhone().equals(phoneno) && admin.get(i).getPassword().equals(pass) ){
                found = true;
                index = i;
            }
        }

        if(found){
            AppData.currentuser = admin.get(index);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Scenes/adminDashboard.fxml"));
            root = loader.load();


            AdminController controller = loader.getController();// this is like importing a class into another class and now we have access to its methods
            controller.displayName(AppData.currentuser.getFirstName());

            stage = (Stage)((Node)e.getSource()).getScene().getWindow();
            scene = new Scene(root);
            stage.setScene(scene);
            stage.show();
        }else{
            errorLabel.setVisible(true);
        }
    }

    public void backout(ActionEvent e) throws IOException {
        Node clickedbutton = (Node)e.getSource();
        String buttonId = clickedbutton.getId();
        FXMLLoader loader;
        if("exitSelect".equals(buttonId)){
            loader = new FXMLLoader(getClass().getResource("/Scenes/employeeSelection.fxml"));
        }else{
            loader = new FXMLLoader(getClass().getResource("/Scenes/accountCreationScene.fxml"));
        }
        switchScene(e,loader);
    }

}
