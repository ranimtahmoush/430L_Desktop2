package com.example.exchange.rates;

import com.example.exchange.Authentication;
import com.example.exchange.ExchangeService;
import com.example.model.ExchangeRates;
import com.example.model.Transaction;
import javafx.application.Platform;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.net.URL;
import java.util.ResourceBundle;

public class Rates implements Initializable {
    public TextField amountTextField;
    public ComboBox<String> fromCurrencyComboBox;
    public ComboBox<String> toCurrencyComboBox;
    public Label resultLabel;
    public Label statusLabel;

    private ExchangeRates exchangeRates;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadExchangeRates();
    }

    public void calculateExchange() {
        if (exchangeRates == null) {
            statusLabel.setText("Exchange rates are still loading.");
            return;
        }

        try {
            double userAmount = Double.parseDouble(amountTextField.getText());
            String fromCurrency = fromCurrencyComboBox.getValue();
            String toCurrency = toCurrencyComboBox.getValue();

            if (fromCurrency == null || toCurrency == null) {
                statusLabel.setText("Select both currencies.");
                return;
            }

            double convertedAmount = convert(userAmount, fromCurrency, toCurrency);
            resultLabel.setText(String.format("%.2f %s", convertedAmount, toCurrency));
            statusLabel.setText("Conversion completed.");

            boolean usdToLbp = "USD".equals(fromCurrency) && "LBP".equals(toCurrency);
            double usdAmount = usdToLbp ? userAmount : convertedAmount;
            double lbpAmount = usdToLbp ? convertedAmount : userAmount;
            addTransaction(new Transaction(usdAmount, lbpAmount, usdToLbp));
        } catch (NumberFormatException exception) {
            statusLabel.setText("Enter a valid amount.");
        }
    }

    public void addTransaction(Transaction transaction) {
        String userToken = Authentication.getInstance().getToken();
        String authorizationHeader = userToken != null ? String.format("Bearer %s", userToken) : null;
        ExchangeService.exchangeApi().addTransaction(transaction, authorizationHeader).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                if (!response.isSuccessful()) {
                    Platform.runLater(() -> statusLabel.setText("Conversion worked, but transaction save failed."));
                    return;
                }

                if (authorizationHeader != null) {
                    Platform.runLater(() -> statusLabel.setText("Conversion completed and transaction saved."));
                }
            }

            @Override
            public void onFailure(Call<Object> call, Throwable throwable) {
                if (authorizationHeader != null) {
                    Platform.runLater(() -> statusLabel.setText("Conversion worked, but transaction save failed."));
                }
            }
        });
    }

    private void loadExchangeRates() {
        ExchangeService.exchangeApi().getExchangeRates().enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<ExchangeRates> call, Response<ExchangeRates> response) {
                if (!response.isSuccessful()) {
                    Platform.runLater(() -> statusLabel.setText("Server returned no exchange rates."));
                    return;
                }

                ExchangeRates body = response.body();
                if (body == null) {
                    Platform.runLater(() -> statusLabel.setText("No exchange rates returned."));
                    return;
                }

                exchangeRates = body;
                Platform.runLater(() -> {
                    fromCurrencyComboBox.getItems().setAll("USD", "LBP");
                    toCurrencyComboBox.getItems().setAll("USD", "LBP");
                    fromCurrencyComboBox.setValue("USD");
                    toCurrencyComboBox.setValue("LBP");
                    statusLabel.setText("Exchange rates loaded.");
                });
            }

            @Override
            public void onFailure(Call<ExchangeRates> call, Throwable throwable) {
                Platform.runLater(() -> statusLabel.setText("Failed to load exchange rates."));
            }
        });
    }

    private double convert(double amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        if ("USD".equals(fromCurrency) && "LBP".equals(toCurrency)) {
            return amount * exchangeRates.getUsdToLbp();
        }
        if ("LBP".equals(fromCurrency) && "USD".equals(toCurrency)) {
            return amount * exchangeRates.getLbpToUsd();
        }
        throw new IllegalArgumentException("Unsupported currency pair.");
    }
}
