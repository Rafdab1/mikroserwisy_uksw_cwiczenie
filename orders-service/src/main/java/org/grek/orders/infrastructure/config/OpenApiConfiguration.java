package org.grek.orders.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(info = @Info(title = "API zamówień", version = "1.0",
        description = "Złóż zamówienie, odczytaj wynik rezerwacji i wyślij zdarzenie anulowania. "
                + "Stan produktu przygotuj i sprawdź w Swagger UI magazynu na porcie 8082."))
public class OpenApiConfiguration {
}
