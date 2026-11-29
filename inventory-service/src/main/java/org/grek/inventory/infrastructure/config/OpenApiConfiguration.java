package org.grek.inventory.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(info = @Info(title = "API magazynu", version = "1.0",
        description = "Przygotuj produkt i obserwuj stan magazynu podczas obsługi zdarzeń. "
                + "Zamówienia składaj i anuluj w Swagger UI zamówień na porcie 8081."))
public class OpenApiConfiguration {
}
