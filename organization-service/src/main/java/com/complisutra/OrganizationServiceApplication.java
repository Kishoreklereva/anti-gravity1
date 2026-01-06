package com.complisutra;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author bharath
 */

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "complisutraAuditAware")
@EnableTransactionManagement
//@EnableCaching
@OpenAPIDefinition(
		info = @Info(
				title = "Organization Service REST API Documentation",
				description = "Complisutra organization REST API Documentation",
				version = "v1",
				contact = @Contact(
						name = "Complisutra",
						email = "info@complisutra.com",
						url = "https://www.complisutra.com"
				),
				license = @License(
						name = "Apache 2.0",
						url = "https://www.complisutra.com"
				)
		),
		externalDocs = @ExternalDocumentation(
				description =  "Complisutra organization REST API Documentation",
				url = "https://www.complisutra.com/swagger-ui.html"
		)
)
@SecurityScheme(name = "complisutraapi", scheme = "Bearer", type = SecuritySchemeType.HTTP, in = SecuritySchemeIn.HEADER)
public class OrganizationServiceApplication {

	/*@Autowired
	private RedisProperties redisProperties;

	@PostConstruct
	public void logRedisConfiguration() {
		String host = redisProperties.getHost();
		int port = redisProperties.getPort();
		System.out.println("Redis Host Port:  "+ host +" :: " + port);
	}*/
	public static void main(String[] args) {
		SpringApplication.run(OrganizationServiceApplication.class, args);
	}

}
