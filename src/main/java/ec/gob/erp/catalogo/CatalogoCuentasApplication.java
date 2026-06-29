package ec.gob.erp.catalogo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "API Catálogo General de Cuentas Contables",
                version = "1.0.0",
                description = "Módulo de gestión del Catálogo General de Cuentas Contables para ERP Gubernamental - Ecuador",
                contact = @Contact(name = "ERP Gubernamental", email = "soporte@erp.gob.ec")
        )
)
public class CatalogoCuentasApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogoCuentasApplication.class, args);
    }
}
