
package com.cafe.Controllers;

import com.cafe.Repositories.UserRepository;
import com.cafe.Users.*;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;

import java.io.IOException;

import static com.cafe.Controllers.AppData.*;

public class AccountCreationController extends PrimaryController {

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


    // Customer Sign Up
    public void submitSignup(ActionEvent e) throws Exception {

        String fname = firstNameField.getText();
        String lname = lastNameField1.getText();
        String phoneno = phoneNoField.getText();
        String pass = passwordField.getText();

        UserRepository userRepository = new UserRepository();

        try {

            if (userRepository.phoneExists(phoneno)) {
                errorLabel.setVisible(true);
                return;
            }

            Customer newCustomer = new Customer(
                    fname, lname, phoneno, pass
            );

            // Save customer in Database
            userRepository.addUser(newCustomer);

            // Add customer to application list
            customer.add(newCustomer);

            AppData.currentuser = newCustomer;

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Scenes/CustomerDashboard.fxml")
            );

            root = loader.load();

            CustomerController controller = loader.getController();
            controller.displayName(newCustomer.getFirstName());

            stage = (Stage) ((Node) e.getSource())
                    .getScene().getWindow();

            if (stage.getScene() != null) {
                stage.getScene().setRoot(root);
            } else {
                scene = new Scene(root);
                stage.setScene(scene);
            }
            stage.show();

        } finally {
            userRepository.close();
        }
    }


    // Navigation Methods

    public void signUpCustomer(ActionEvent e) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Scenes/signUpAsCustomer.fxml")
        );

        switchScene(e, loader);
    }


    public void signInEmployee(ActionEvent e) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Scenes/employeeSelection.fxml")
        );

        switchScene(e, loader);
    }


    public void selectCashier(ActionEvent e) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Scenes/loginAsCashier.fxml")
        );

        switchScene(e, loader);
    }


    public void selectAdmin(ActionEvent e) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Scenes/loginAsAdmin.fxml")
        );

        switchScene(e, loader);
    }


    public void loginCustomer(ActionEvent e) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/Scenes/loginAsCustomer.fxml")
        );

        switchScene(e, loader);
    }


    // Customer Login
    public void submitlogin(ActionEvent e) throws IOException {

        String phoneno = phoneNoField.getText();
        String pass = passwordField.getText();

        int index = 0;
        boolean found = false;

        for (int i = 0; i < customer.size(); i++) {

            if (customer.get(i).getPhone().equals(phoneno)
                    && customer.get(i).getPassword().equals(pass)) {

                found = true;
                index = i;
                break;
            }
        }

        if (found) {

            AppData.currentuser = customer.get(index);

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Scenes/CustomerDashboard.fxml")
            );

            root = loader.load();

            CustomerController controller = loader.getController();

            controller.displayName(
                    AppData.currentuser.getFirstName()
            );

            stage = (Stage) ((Node) e.getSource())
                    .getScene().getWindow();

            if (stage.getScene() != null) {
                stage.getScene().setRoot(root);
            } else {
                scene = new Scene(root);
                stage.setScene(scene);
            }
            stage.show();

        } else {
            errorLabel.setVisible(true);
        }
    }


    // Cashier Login
    public void loginCashier(ActionEvent e) throws IOException {

        String phoneno = phoneNoField.getText();
        String pass = passwordField.getText();

        int index = 0;
        boolean found = false;

        for (int i = 0; i < cashier.size(); i++) {

            if (cashier.get(i).getPhone().equals(phoneno)
                    && cashier.get(i).getPassword().equals(pass)) {

                found = true;
                index = i;
                break;
            }
        }

        if (found) {

            AppData.currentuser = cashier.get(index);

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Scenes/cashierDashboard.fxml")
            );

            root = loader.load();

            CashierController controller = loader.getController();

            controller.displayName(
                    AppData.currentuser.getFirstName()
            );

            stage = (Stage) ((Node) e.getSource())
                    .getScene().getWindow();

            if (stage.getScene() != null) {
                stage.getScene().setRoot(root);
            } else {
                scene = new Scene(root);
                stage.setScene(scene);
            }
            stage.show();

        } else {
            errorLabel.setVisible(true);
        }
    }


    // Admin Login
    public void loginAdmin(ActionEvent e) throws IOException {

        String phoneno = phoneNoField.getText();
        String pass = passwordField.getText();

        int index = 0;
        boolean found = false;

        for (int i = 0; i < admin.size(); i++) {

            if (admin.get(i).getPhone().equals(phoneno)
                    && admin.get(i).getPassword().equals(pass)) {

                found = true;
                index = i;
                break;
            }
        }

        if (found) {

            AppData.currentuser = admin.get(index);

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Scenes/adminDashboard.fxml")
            );

            root = loader.load();

            AdminController controller = loader.getController();

            controller.displayName(
                    AppData.currentuser.getFirstName()
            );

            stage = (Stage) ((Node) e.getSource())
                    .getScene().getWindow();

            if (stage.getScene() != null) {
                stage.getScene().setRoot(root);
            } else {
                scene = new Scene(root);
                stage.setScene(scene);
            }
            stage.show();

        } else {
            errorLabel.setVisible(true);
        }
    }


    // Back Navigation
    public void backout(ActionEvent e) throws IOException {

        Node clickedbutton = (Node) e.getSource();

        String buttonId = clickedbutton.getId();

        FXMLLoader loader;

        if ("exitSelect".equals(buttonId)) {

            loader = new FXMLLoader(
                    getClass().getResource("/Scenes/employeeSelection.fxml")
            );

        } else {

            loader = new FXMLLoader(
                    getClass().getResource("/Scenes/accountCreationScene.fxml")
            );
        }

        switchScene(e, loader);
    }

}
