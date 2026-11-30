package org.grek.orders;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "API zamówień", version = "1.0",
        description = "Złóż zamówienie, odczytaj wynik rezerwacji i wyślij zdarzenie anulowania. "
                + "Stan produktu przygotuj i sprawdź w Swagger UI magazynu na porcie 8082."))
@SpringBootApplication
public class OrdersApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrdersApplication.class, args);
    }
}
