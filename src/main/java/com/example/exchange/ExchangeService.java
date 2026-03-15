package com.example.exchange;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public final class ExchangeService {
    private static final String DEFAULT_BASE_URL = "http://localhost:5000/";

    private static Exchange exchangeApi;

    private ExchangeService() {
    }

    public static Exchange exchangeApi() {
        if (exchangeApi == null) {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(resolveBaseUrl())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            exchangeApi = retrofit.create(Exchange.class);
        }
        return exchangeApi;
    }

    private static String resolveBaseUrl() {
        String configuredBaseUrl = System.getProperty("exchange.api.baseUrl");
        if (configuredBaseUrl == null || configuredBaseUrl.isBlank()) {
            configuredBaseUrl = System.getenv("EXCHANGE_API_BASE_URL");
        }
        if (configuredBaseUrl == null || configuredBaseUrl.isBlank()) {
            return DEFAULT_BASE_URL;
        }
        return configuredBaseUrl.endsWith("/") ? configuredBaseUrl : configuredBaseUrl + "/";
    }
}
