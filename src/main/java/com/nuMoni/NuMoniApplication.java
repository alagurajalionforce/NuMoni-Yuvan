package com.nuMoni;



import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;



@SpringBootApplication
@EnableMongoAuditing
@EnableScheduling
public class NuMoniApplication {

	public static void main(String[] args) {
		SpringApplication.run(NuMoniApplication.class, args);
	}

/*
	@Bean
	CommandLineRunner initBank(PaymentGatewayService paymentGatewayService) {
		return args -> {
			Map<String,String> bankList = paymentGatewayService.getHorizonPayBankList();
			UserThreadDetails userThreadDetails = new UserThreadDetails();
			userThreadDetails.setBankInformation(bankList);
			UserThreadLocal.set(userThreadDetails);
		};
	}*/


}
