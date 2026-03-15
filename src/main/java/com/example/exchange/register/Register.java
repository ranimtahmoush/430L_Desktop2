package com.example.exchange.register;

import com.example.exchange.Authentication;
import com.example.exchange.ExchangeService;
import com.example.exchange.OnPageCompleteListener;
import com.example.exchange.PageCompleter;
import com.example.model.Token;
import com.example.model.User;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Register implements PageCompleter {
    public TextField usernameTextField;
    public TextField passwordTextField;
    public Label statusLabel;

    private OnPageCompleteListener onPageCompleteListener;

    @Override
    public void setOnPageCompleteListener(OnPageCompleteListener onPageCompleteListener) {
        this.onPageCompleteListener = onPageCompleteListener;
    }

    public void register(ActionEvent actionEvent) {
        String username = usernameTextField.getText();
        String password = passwordTextField.getText();
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            statusLabel.setText("Enter both username and password.");
            return;
        }

        statusLabel.setText("Creating account...");
        User user = new User(username, password);
        ExchangeService.exchangeApi().addUser(user).enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful()) {
                    Platform.runLater(() -> statusLabel.setText("Registration failed."));
                    return;
                }

                ExchangeService.exchangeApi().authenticate(user).enqueue(new Callback<>() {
                    @Override
                    public void onResponse(Call<Token> call, Response<Token> response) {
                        Token token = response.body();
                        if (token != null) {
                            Authentication.getInstance().saveToken(token.getToken());
                            Platform.runLater(() -> {
                                statusLabel.setText("Registration successful.");
                                if (onPageCompleteListener != null) {
                                    onPageCompleteListener.onPageCompleted();
                                }
                            });
                            return;
                        }

                        Platform.runLater(() -> statusLabel.setText("Account created, but login failed."));
                    }

                    @Override
                    public void onFailure(Call<Token> call, Throwable throwable) {
                        Platform.runLater(() -> statusLabel.setText("Account created, but server login failed."));
                    }
                });
            }

            @Override
            public void onFailure(Call<User> call, Throwable throwable) {
                Platform.runLater(() -> statusLabel.setText("Unable to reach the server."));
            }
        });
    }
}
