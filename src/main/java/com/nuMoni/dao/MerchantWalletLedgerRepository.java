package com.nuMoni.dao;

import com.nuMoni.dto.ChatRes;
import com.nuMoni.model.MerchantWalletLedger;
import com.nuMoni.payload.response.MerchantTransaction;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantWalletLedgerRepository extends MongoRepository<MerchantWalletLedger, String> {

	@Aggregation(pipeline = {
			"       {  " + "              '$lookup' : {  " + "                  'from' :   'customerDetails',  "
					+ "                  'localField' :   'customerId',  "
					+ "                  'foreignField' :   '_id',  " + "                  'as' :   'customer'  "
					+ "            }  " + "        } ",
			"      {    " + " '$match': { " + " 'merchantId' : ?0 " + " } " + "        } ",
			"        {  " + "    '$project' : { " + "    'customerId' : '$customerId', "
					+ "                'merchantId' : '$merchantId', "
					+ "                'customername' : '$customer.name', "
					+ "                'customerUserid' : '$customer.userId', "
					+ "                'createdDt' : '$createdDt', " + " 'type' :'$type' , "
					+ " 'transactionId':'$transactionId', " + " 'trnType':'$trn_type', "
					+ "  'trnInAmount':'$trn_in_amount', "
					+ "  'balanceAmount':'$balance_amount' "
					+ "  'trnOutAmount':'$trn_out_amount' " + "            }"
					+ "        }   " })
	AggregationResults<MerchantTransaction> findAllMerchantId(String merchantId);


	@Aggregation(pipeline = {
					"       {  "
					+ "              '$lookup' : {  "
					+ "                  'from' :   'customerDetails',  "
					+ "                  'localField' :   'customerId',  "
					+ "                  'foreignField' :   '_id',  "
					+ "                  'as' :   'customer'  "
					+ "            }  "
					+ "      } ",
					"       {  "
					+ "              '$lookup' : {  "
					+ "                  'from' :   'merchantDetails',  "
					+ "                  'localField' :   'merchantId',  "
					+ "                  'foreignField' :   '_id',  "
					+ "                  'as' :   'merchant'  "
					+ "            }  "
					+ "      } ",
					"        {  "
					+ "    '$project' : { "
					+ "    			   'customerId' : '$customerId', "
					+ "                'customername' : '$customer.name', "
					+ "                'merchantId' : '$merchantId', "
					+ "                'merchantName' : '$merchant.businessName', "
					+ "                'customerUserid' : '$customer.userId', "
					+ "                'createdDt' : '$createdDt', "
					+ " 				'type' :'$type' , "
					+ " 				'transactionId':'$transactionId', "
					+ " 				'trnType':'$trn_type', "
					+ "  				'trnInAmount':'$trn_in_amount', "
					+ "  				'trnOutAmount':'$trn_out_amount' "
					+ "  				'balanceAmount':'$balance_amount' "
					+ "            }"
					+ "        }   " })
	AggregationResults<MerchantTransaction> findAllMerchantLedger();



	@Aggregation(pipeline = {
					"       {  "
					+ "              '$lookup' : {  "
					+ "                  'from' :   'customerDetails',  "
					+ "                  'localField' :   'customerId',  "
					+ "                  'foreignField' :   '_id',  "
					+ "                  'as' :   'customer'  "
					+ "            }  "
					+ "      } ",

					"       {  "
					+ "              '$lookup' : {  "
					+ "                  'from' :   'merchantDetails',  "
					+ "                  'localField' :   'merchantId',  "
					+ "                  'foreignField' :   '_id',  "
					+ "                  'as' :   'merchant'  "
					+ "            }  "
					+ "      } ",

			"       {  "
					+ "              '$lookup' : {  "
					+ "                  'from' :   'invoice',  "
					+ "                  'localField' :   'invoiceRefId',  "
					+ "                  'foreignField' :   '_id',  "
					+ "                  'as' :   'invoice'  "
					+ "            }  "
					+ "      } ",

					"      {    "
					+ "      '$match': { "
					+ " 			'transactionId' : ?0 "
					+ "     		} "
					+ "     } ",

					"      {  "
					+ "    '$project' : { "
					+ "    			   'customerId' : '$customerId', "
					+ "                'customername' : '$customer.name', "
					+ "                'merchantId' : '$merchantId', "
					+ "                'merchantName' : '$merchant.businessName', "
					+ "                'customerUserid' : '$customer.userId', "
					+ "                'createdDt' : '$createdDt', "
					+ " 				'type' :'$type' , "
					+ " 				'transactionId':'$transactionId', "
					+ " 				'trnType':'$trn_type', "
					+ "  				'trnInAmount':'$trn_in_amount', "
					+ "  				'trnOutAmount':'$trn_out_amount' "
					+ "  				'balanceAmount':'$balance_amount' "
					+ "  				'invoiceId':'$invoiceRefId' "
					+ "  				'invoiceNo':'$invoiceNo' "
					+ "  				'dealId':'$invoice.dealId' "
					+ "  				'tipAmt':'$invoice.tipAmount' "
					+ "  				'invoiceAmount':'$invoice.invoiceAmount' "
					+ "            }"
					+ "    }   " })
	AggregationResults<MerchantTransaction> findMerchantLedgerByTransactionId(String transactionId);



	Optional<MerchantWalletLedger> findByOrderNo(String s);
}
