package com.nuMoni.dao;

import com.nuMoni.model.CustomerWalletLedger;
import com.nuMoni.payload.response.MerchantTransaction;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerWalletLedgerRepository extends MongoRepository<CustomerWalletLedger, String> {

    Optional<CustomerWalletLedger> findByCustomerIdAndType(String customerId, String type);


    @Aggregation(pipeline = {
            "       {  " + "             "
                    + "            '$lookup' : {  "
                    + "                  'from' :   'merchantDetails',  "
                    + "                  'localField' :   'merchantId',  "
                    + "                  'foreignField' :   '_id',  "
                    + "                  'as' :   'merchant'  "
                    + "            }  "
                    + "        } ",
            "      {    "
                    + "       '$match': { "
                    + "       'customerId' : ?0 "
                    + "      } "
                    + "     } ",
            "        {  "
                    + "    '$project' : { "
                    + "                'customerId' : '$customerId', "
                    + "                'merchantId' : '$merchantId', "
                    + "                'merchantName' : '$merchant.businessName', "
                    + "                'merchantUserid' : '$merchant.userId', "
                    + "                'merchantImage' : '$merchant.businessImagePath', "
                    + "                'createdDt' : '$createdDt', "
                    + "                'type' :'$type' , "
                    + "                'transactionId':'$transactionId', "
                    + "                'trnType':'$trn_type', "
                    + "                'trnInAmount':'$trn_in_amount', "
                    + "                'balanceAmount':'$balance_amount' "
                    + "                'trnOutAmount':'$trn_out_amount' "
                    + "            }"
                    + "        }   "})
    AggregationResults<MerchantTransaction> findAllCustomerId(String merchantId);



  @Aggregation(pipeline = {
                  "       {  " + "             "
                  + "            '$lookup' : {  "
                  + "                  'from' :   'merchantDetails',  "
                  + "                  'localField' :   '$merchantId',  "
                  + "                  'foreignField' :   '_id',  "
                  + "                  'as' :   'merchant'  "
                  + "            }  "
                  + "        } ",
                  "      {    "
                  + "       '$match': { "
                  + "             '$and' : ["
                  + "                    { " +
                    "                        'customerId' : ?0 " +
                    "                    }, " +
                    "                    {  " +
                    "                        'merchant.businessName' : ?1 "+
                    "                    }"+
                    "                ]" +
                    "         } "
                  + "     } ",
                    "        {  "
                  + "    '$project' : { "
                  + "                'customerId' : '$customerId', "
                  + "                'merchantId' : '$merchantId', "
                  + "                'merchantName' : '$merchant.businessName', "
                  + "                'merchantUserid' : '$merchant.userId', "
                  + "                'merchantImage' : '$merchant.businessImagePath', "
                  + "                'createdDt' : '$createdDt', "
                  + "                'type' :'$type' , "
                  + "                'transactionId':'$transactionId', "
                  + "                'trnType':'$trn_type', "
                  + "                'trnInAmount':'$trn_in_amount', "
                  + "                'balanceAmount':'$balance_amount' "
                  + "                'trnOutAmount':'$trn_out_amount' "
                  + "            }"
                  + "        }   "})
  AggregationResults<MerchantTransaction> findAllCustomerIdAndMerchantname(String merchantId, String merchantName);






    @Aggregation(pipeline = {
            "       {  " + "             "
                    + "            '$lookup' : {  "
                    + "                  'from' :   'merchantDetails',  "
                    + "                  'localField' :   'merchantId',  "
                    + "                  'foreignField' :   '_id',  "
                    + "                  'as' :   'merchant'  "
                    + "            }  "
                    + "        } ",

            "       {  " + "             "
                    + "            '$lookup' : {  "
                    + "                  'from' :   'customerDetails',  "
                    + "                  'localField' :   'customerId',  "
                    + "                  'foreignField' :   '_id',  "
                    + "                  'as' :   'customer'  "
                    + "            }  "
                    + "        } ",

            "        {  "
                    + "    '$project' : { "
                    + "                'customerId' : '$customerId', "
                    + "                'merchantId' : '$merchantId', "
                    + "                'customername' : '$customer.name', "
                    + "                'customerUserid' : '$customer.userId', "
                    + "                'merchantName' : '$merchant.businessName', "
                    + "                'merchantUserid' : '$merchant.userId', "
                    + "                'merchantImage' : '$merchant.businessImagePath', "
                    + "                'createdDt' : '$createdDt', "
                    + "                'type' :'$type' , "
                    + "                'transactionId':'$transactionId', "
                    + "                'trnType':'$trn_type', "
                    + "                'trnInAmount':'$trn_in_amount', "
                    + "                'balanceAmount':'$balance_amount' "
                    + "                'trnOutAmount':'$trn_out_amount' "
                    + "            }"
                    + "        }   "})
    AggregationResults<MerchantTransaction> findAllCustomerTransaction();


}
