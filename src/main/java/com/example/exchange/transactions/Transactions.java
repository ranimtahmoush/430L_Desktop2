package com.example.exchange.transactions;

import com.example.exchange.Authentication;
import com.example.exchange.ExchangeService;
import com.example.model.Transaction;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class Transactions implements Initializable {
    public TableView<Transaction> tableView;
    public TableColumn<Transaction, Integer> idColumn;
    public TableColumn<Transaction, Double> usdAmountColumn;
    public TableColumn<Transaction, Double> lbpAmountColumn;
    public TableColumn<Transaction, Boolean> usdToLbpColumn;
    public TableColumn<Transaction, Integer> userIdColumn;
    public TableColumn<Transaction, String> dateColumn;
    public Label statusLabel;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        ObservableList<Transaction> transactionObservableList = FXCollections.observableArrayList();

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usdAmountColumn.setCellValueFactory(new PropertyValueFactory<>("usdAmount"));
        lbpAmountColumn.setCellValueFactory(new PropertyValueFactory<>("lbpAmount"));
        usdToLbpColumn.setCellValueFactory(new PropertyValueFactory<>("usdToLbp"));
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("addedDate"));
        tableView.setItems(transactionObservableList);

        String userToken = Authentication.getInstance().getToken();
        if (userToken == null || userToken.isBlank()) {
            statusLabel.setText("Sign in to view transactions.");
            return;
        }

        String authorizationHeader = String.format("Bearer %s", userToken);
        ExchangeService.exchangeApi().getTransactions(authorizationHeader).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Transaction>> call, Response<List<Transaction>> response) {
                if (!response.isSuccessful()) {
                    Platform.runLater(() -> statusLabel.setText("Failed to load transactions."));
                    return;
                }

                List<Transaction> body = response.body();
                if (body == null) {
                    Platform.runLater(() -> statusLabel.setText("No transactions returned."));
                    return;
                }
                Platform.runLater(() -> {
                    transactionObservableList.setAll(body);
                    statusLabel.setText(body.isEmpty() ? "No transactions found." : "Transactions loaded.");
                });
            }

            @Override
            public void onFailure(Call<List<Transaction>> call, Throwable throwable) {
                Platform.runLater(() -> statusLabel.setText("Unable to reach the server."));
            }
        });
    }
}
