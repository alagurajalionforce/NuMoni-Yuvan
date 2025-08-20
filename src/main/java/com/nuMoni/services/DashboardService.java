package com.nuMoni.services;

import com.nuMoni.dao.CustomerDetailsRepository;
import com.nuMoni.dao.CustomerWalletLedgerRepository;
import com.nuMoni.dao.MerchantDetailsRepository;
import com.nuMoni.dao.MerchantWalletLedgerRepository;
import com.nuMoni.model.CustomerDetails;
import com.nuMoni.model.MerchantDetails;
import com.nuMoni.model.SupportTicket;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    MerchantDetailsRepository merchantDetailsRepository;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    CustomerWalletLedgerRepository customerWalletLedgerRepository;

    @Autowired
    MerchantWalletLedgerRepository merchantWalletLedgerRepository;


    @Autowired
    PaymentGatewayService paymentGatewayService;

    @Autowired
    MongoTemplate mongoTemplate;

    public ResponseEntity<?> dashboard(String startDate, String endDate) {
        Date fromDate = null;
        Date toDate = null;
        if (startDate != null) {
            LocalDate localDateFrom = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime startOfDayUTC = localDateFrom.atStartOfDay(ZoneOffset.UTC);
            fromDate = Date.from(startOfDayUTC.toInstant());
        }
        if (endDate != null) {
            LocalDate localDateEnd = LocalDate.parse(endDate, DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            // Convert to UTC ZonedDateTime
            ZonedDateTime endOfDayUTC = localDateEnd.plusDays(1).atStartOfDay(ZoneOffset.UTC);
            toDate = Date.from(endOfDayUTC.toInstant());
        }

        Map<String, Object> resultMap = new HashMap<>();

        Map<String, String> customerMap = getCustomer(fromDate, toDate);
        resultMap.put("customers", customerMap);
        Map<String, String> mechantMap = getMerchants(fromDate, toDate);
        resultMap.put("merchants", mechantMap);
        Map<String, Object> transactionMap = getTransaction(fromDate, toDate);
        resultMap.put("transaction", transactionMap);
        Map<String, Object> tickets = getTickets(fromDate, toDate);
        resultMap.put("tickets", tickets);

        return new ResponseEntity<Map<String, Object>>(resultMap, HttpStatus.OK);

    }

    public Map<String, String> getCustomer(Date fromDate, Date toDate) {
        Map<String, String> customerMap = new HashMap<>();

        long total = mongoTemplate.getCollection("customerDetails").countDocuments();

        customerMap.put("total", String.valueOf(total));

        Query query = new Query();
        query.addCriteria(Criteria.where("createdDt").gte(fromDate).lte(toDate));
        long selectDatePeriod = mongoTemplate.count(query, CustomerDetails.class);
        customerMap.put("datePeriod", String.valueOf(selectDatePeriod));

        return customerMap;
    }

    public Map<String, String> getMerchants(Date fromDate, Date toDate) {
        Map<String, String> merchentMap = new HashMap<>();

        long total = mongoTemplate.getCollection("merchantDetails").countDocuments();

        merchentMap.put("total", String.valueOf(total));

        Query query = new Query();
        query.addCriteria(Criteria.where("createdDt").gte(fromDate).lte(toDate));
        long selectDatePeriod = mongoTemplate.count(query, MerchantDetails.class);
        merchentMap.put("datePeriod", String.valueOf(selectDatePeriod));

        return merchentMap;
    }

    public Map<String, Object> getTransaction(Date fromDate, Date toDate) {

        System.out.println("fromDate == " + fromDate);
        System.out.println("toDate == " + toDate);
        Map<String, Object> transactionMap = new HashMap<>();

        try {
            Aggregation aggregation = null;
            AggregationResults<Document> results = null;

            aggregation = Aggregation.newAggregation(
                    //Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("trn_in_amount").as("totalCredit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);

            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double totalCredit = (Double) results.getUniqueMappedResult().get("totalCredit");
                transactionMap.put("totalCredit", totalCredit);
            } else {
                transactionMap.put("totalCredit", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("trn_in_amount").as("credit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);

            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double credit = (Double) results.getUniqueMappedResult().get("credit");
                transactionMap.put("credit", credit);
            } else {
                transactionMap.put("credit", 0);
            }


            aggregation = Aggregation.newAggregation(
                    //Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("trn_out_amount").as("totalDebit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            if (results.getUniqueMappedResult() != null) {
                Double totalDebit = (Double) results.getUniqueMappedResult().get("totalDebit");
                transactionMap.put("totalDebit", totalDebit);
            } else {
                transactionMap.put("totalDebit", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("trn_out_amount").as("debit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            if (results.getUniqueMappedResult() != null) {
                Double debit = (Double) results.getUniqueMappedResult().get("debit");
                transactionMap.put("debit", debit);
            } else {
                transactionMap.put("debit", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("type").is("LOAD_MONEY")),
                    Aggregation.group().sum("trn_in_amount").as("totalTopUp")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);

            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double totalTopUp = (Double) results.getUniqueMappedResult().get("totalTopUp");
                transactionMap.put("totalLoadMoney", totalTopUp);
            } else {
                transactionMap.put("totalLoadMoney", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("LOAD_MONEY")),
                    Aggregation.group().sum("trn_in_amount").as("loadMoney")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            if (results.getUniqueMappedResult() != null) {
                Double loadMoney = (Double) results.getUniqueMappedResult().get("loadMoney");
                transactionMap.put("loadMoney", loadMoney);
            } else {
                transactionMap.put("loadMoney", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("BONUS")),
                    Aggregation.group().sum("trn_in_amount").as("bonus")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);

            if (results.getUniqueMappedResult() != null) {
                Double bonus = (Double) results.getUniqueMappedResult().get("bonus");
                transactionMap.put("bonus", bonus);
            } else {
                transactionMap.put("bonus", 0);
            }


            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("type").is("BONUS")),
                    Aggregation.group().sum("trn_in_amount").as("totalBonus")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double totalBonus = (Double) results.getUniqueMappedResult().get("totalBonus");
                transactionMap.put("totalBonus", totalBonus);
            } else {
                transactionMap.put("totalBonus", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("PURCHASE")),
                    Aggregation.group().sum("trn_out_amount").as("purchase")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);

            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double purchase = (Double) results.getUniqueMappedResult().get("purchase");
                transactionMap.put("purchase", purchase);
            } else {
                transactionMap.put("purchase", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("type").is("PURCHASE")),
                    Aggregation.group().sum("trn_out_amount").as("totalPurchase")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            System.out.println("totalPurchase == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double totalPurchase = (Double) results.getUniqueMappedResult().get("totalPurchase");
                transactionMap.put("totalPurchase", totalPurchase);
            } else {
                transactionMap.put("totalPurchase", 0);
            }


            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("SHARE_MONEY_CREDIT")),
                    Aggregation.group().sum("trn_in_amount").as("shareMoneyCredit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double shareMoneyCredit = (Double) results.getUniqueMappedResult().get("shareMoneyCredit");
                transactionMap.put("shareMoneyCredit", shareMoneyCredit);
            } else {
                transactionMap.put("shareMoneyCredit", 0);
            }


            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("SHARE_MONEY_DEBIT")),
                    Aggregation.group().sum("trn_out_amount").as("shareMoneyDebit")
            );
            results = mongoTemplate.aggregate(aggregation, "customer_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double shareMoneyDebit = (Double) results.getUniqueMappedResult().get("shareMoneyDebit");
                transactionMap.put("shareMoneyDebit", shareMoneyDebit);
            } else {
                transactionMap.put("shareMoneyDebit", 0);
            }

            // merchant_ledger

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("SALES")),
                    Aggregation.group().sum("trn_in_amount").as("sales")
            );
            results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double sales = (Double) results.getUniqueMappedResult().get("sales");
                transactionMap.put("totalSales", sales);
            } else {
                transactionMap.put("totalSales", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("SERVICE_FEE")),
                    Aggregation.group().sum("trn_out_amount").as("serviceFee")
            );
            results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double serviceFee = (Double) results.getUniqueMappedResult().get("serviceFee");
                transactionMap.put("serviceFee", serviceFee);
            } else {
                transactionMap.put("serviceFee", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("type").is("SERVICE_FEE")),
                    Aggregation.group().sum("trn_out_amount").as("totalServiceFee")
            );
            results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double serviceFee = (Double) results.getUniqueMappedResult().get("totalServiceFee");
                transactionMap.put("totalServiceFee", serviceFee);
            } else {
                transactionMap.put("totalServiceFee", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate).and("type").is("PAY_OUT")),
                    Aggregation.group().sum("trn_out_amount").as("payOut")
            );
            results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double payOut = (Double) results.getUniqueMappedResult().get("payOut");
                transactionMap.put("payOut", payOut);
            } else {
                transactionMap.put("payOut", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("type").is("PAY_OUT")),
                    Aggregation.group().sum("trn_out_amount").as("totalPayOut")
            );
            results = mongoTemplate.aggregate(aggregation, "merchant_wallet_ledger", Document.class);
            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double payOut = (Double) results.getUniqueMappedResult().get("totalPayOut");
                transactionMap.put("totalPayOut", payOut);
            } else {
                transactionMap.put("totalPayOut", 0);
            }

            aggregation = Aggregation.newAggregation(
                    //Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("fee").as("fee")
            );
            results = mongoTemplate.aggregate(aggregation, "transaction_success", Document.class);
            if (results.getUniqueMappedResult() != null) {
                Double totalHorizonPayFee = (Double) results.getUniqueMappedResult().get("fee");
                transactionMap.put("totalHorizonPayFee", totalHorizonPayFee);
            } else {
                transactionMap.put("totalHorizonPayFee", 0);
            }

            aggregation = Aggregation.newAggregation(
                    Aggregation.match(Criteria.where("createdDt").gte(fromDate).lte(toDate)),
                    Aggregation.group().sum("fee").as("fee")
            );
            results = mongoTemplate.aggregate(aggregation, "transaction_success", Document.class);

            System.out.println("results == " + results.getUniqueMappedResult());
            if (results.getUniqueMappedResult() != null) {
                Double credit = (Double) results.getUniqueMappedResult().get("fee");
                transactionMap.put("selectPeriodHorizonPayFee", credit);
            } else {
                transactionMap.put("selectPeriodHorizonPayFee", 0);
            }


            String bankBalance = paymentGatewayService.getWalletBalance();
            if (bankBalance != null) {
                transactionMap.put("bankBalance", bankBalance);
            } else {
                transactionMap.put("bankBalance", 0);
            }


        } catch (Exception e) {
            e.printStackTrace();
        }


        return transactionMap;
    }


    public Map<String, Object> getTickets(Date fromDate, Date toDate) {

        System.out.println("fromDate == " + fromDate);
        System.out.println("toDate == " + toDate);
        Map<String, Object> ticketMap = new HashMap<>();

        try {


            long total = mongoTemplate.getCollection("support_ticket").countDocuments();

            ticketMap.put("totalTickets", total);

            ticketMap.put("pendingTickets", pendingTickets(fromDate, toDate));

            ticketMap.put("totalPendingTickets", pendingTickets());

            ticketMap.put("processingTickets", processingTickets(fromDate, toDate));

            ticketMap.put("totalProcessingTickets", processingTickets());

            ticketMap.put("completedTickets", completeTickets(fromDate, toDate));

            ticketMap.put("totalCompletedTickets", completeTickets());

            return ticketMap;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return ticketMap;
    }

    public String pendingTickets(Date fromDate, Date toDate) {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is("Pending").and("raiseDate").gte(fromDate).lte(toDate));
        Long pendingTickets = mongoTemplate.count(query, SupportTicket.class);
        return String.valueOf(pendingTickets);
    }

    public String pendingTickets() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").is("Pending"));
        Long pendingTickets = mongoTemplate.count(query, SupportTicket.class);
        return String.valueOf(pendingTickets);
    }

    public String completeTickets(Date fromDate, Date toDate) {
        Query query = new Query();
        query.addCriteria(Criteria.where
                        ("status").is("Completed")
                .and("raiseDate").gte(fromDate).lte(toDate));
        Long completedTickets = mongoTemplate.count(query, SupportTicket.class);

        return String.valueOf(completedTickets);
    }

    public String completeTickets() {
        Query query = new Query();
        query.addCriteria(Criteria.where
                ("status").is("Completed"));
        Long completedTickets = mongoTemplate.count(query, SupportTicket.class);

        return String.valueOf(completedTickets);
    }

    public String processingTickets(Date fromDate, Date toDate) {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").nin("Pending", "Completed")
                .and("raiseDate").gte(fromDate).lte(toDate));
        long processingTickets = mongoTemplate.count(query, SupportTicket.class);

        return String.valueOf(processingTickets);
    }

    public String processingTickets() {
        Query query = new Query();
        query.addCriteria(Criteria.where("status").nin("Pending", "Completed")
        );
        long processingTickets = mongoTemplate.count(query, SupportTicket.class);

        return String.valueOf(processingTickets);
    }
}
