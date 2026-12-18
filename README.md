# Exchange Rates Desktop Client

A JavaFX desktop application built for EECE 430L. It includes login, registration, exchange-rate views, and transactions. The client uses Retrofit and Gson to communicate with the exchange-rate API.

## Run locally on Windows

Install JDK 17 or later and Maven, then run this command from the repository root:

```sh
mvn javafx:run
```

The [Maven configuration](pom.xml) targets Windows. Features that fetch data or authenticate require the corresponding API service.
