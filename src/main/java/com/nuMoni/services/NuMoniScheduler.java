package com.nuMoni.services;

import com.nuMoni.dao.NuMoniTransactionFailureRepository;
import com.nuMoni.dao.NuMoniTransactionSuccessRepository;
import com.nuMoni.dao.NuMoniTransactionValidationRepository;
import com.nuMoni.model.NuMoniTransactionValidation;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Date;

@Component
public class NuMoniScheduler {


    @Autowired
    NuMoniTransactionSuccessRepository nuMoniTransactionSuccessRepository;

    @Autowired
    NuMoniTransactionFailureRepository nuMoniTransactionFailureRepository;


    @Autowired
    PaymentGatewayService paymentGatewayService;


    @Autowired
    MongoTemplate mongoTemplate;


    @Autowired
    NuMoniTransactionValidationRepository nuMoniTransactionValidationRepository;

    // Runs every 10 seconds
    //@Scheduled(fixedRate = 10000)
    @Scheduled(cron = "0 59 * * * *") // Every hour at minute 59
    public void runJob() {
        System.out.println("Job executed at: " + java.time.LocalDateTime.now());
        updateNumoniValidation();
    }


    private void updateNumoniValidation() {


        Aggregation aggregation = null;
        AggregationResults<Document> results = null;

        Double totalTopUp = 0.0;
        Double totalBonus = 0.0;
        Double serviceFee = 0.0;
        Double payOut = 0.0;
        Double walletBankBalance = 0.0;

        String bankBalance = paymentGatewayService.getWalletBalance();
        if (bankBalance != null) {
            walletBankBalance = Double.valueOf(bankBalance);
        }

        aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").is("LOAD_MONEY")),
                Aggregation.group().sum("trn_in_amount").as("totalTopUp")
        );
        results = mongoTemplate.aggregate(aggregation, "transaction_success", Document.class);

        System.out.println("results == " + results.getUniqueMappedResult());
        if (results.getUniqueMappedResult() != null) {
            totalTopUp = (Double) results.getUniqueMappedResult().get("totalTopUp");
        }

        aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").is("BONUS")),
                Aggregation.group().sum("trn_in_amount").as("totalBonus")
        );
        results = mongoTemplate.aggregate(aggregation, "transaction_success", Document.class);
        System.out.println("results == " + results.getUniqueMappedResult());
        if (results.getUniqueMappedResult() != null) {
            totalBonus = (Double) results.getUniqueMappedResult().get("totalBonus");
        }

        aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").is("SERVICE_FEE")),
                Aggregation.group().sum("trn_out_amount").as("totalServiceFee")
        );
        results = mongoTemplate.aggregate(aggregation, "transaction_success", Document.class);
        System.out.println("results == " + results.getUniqueMappedResult());
        if (results.getUniqueMappedResult() != null) {
            serviceFee = (Double) results.getUniqueMappedResult().get("totalServiceFee");
        }

        aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("type").is("PAY_OUT")),
                Aggregation.group().sum("trn_out_amount").as("totalPayOut")
        );
        results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
        System.out.println("results == " + results.getUniqueMappedResult());
        if (results.getUniqueMappedResult() != null) {
            payOut = (Double) results.getUniqueMappedResult().get("totalPayOut");
        }



        Double result = (totalTopUp + serviceFee ) - (payOut) ;

        double epsilon = 0.000001; // acceptable difference

        String status = null; // acceptable difference

        Double checkBalance = walletBankBalance - result;

        if (Math.abs(walletBankBalance - result) < epsilon) {
            status = "success";
        } else if(checkBalance > 0){
            status = "success";
        }else {
            status = "failure";
        }

        NuMoniTransactionValidation validation= new NuMoniTransactionValidation();
        validation.setDate(new Date());
        validation.setTime(LocalDateTime.now().toLocalTime());
        validation.setTotalBonus(totalBonus);
        validation.setTotalPayOut(payOut);
        validation.setTotalTopUp(totalTopUp);
        validation.setTotalServiceFee(serviceFee);
        validation.setWalletBankBalance(walletBankBalance);
        validation.setActualBalance(result);

        nuMoniTransactionValidationRepository.save(validation);

    }
}
