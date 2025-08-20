package com.nuMoni.dao;

import com.nuMoni.dto.ChatRes;
import com.nuMoni.model.ChatDetails;
import com.nuMoni.payload.response.CustomerChatRes;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatDetailsRepository extends MongoRepository<ChatDetails, String> {


    @Aggregation(pipeline = {
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'customerDetails', " +
                    "            localField: 'customerId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'customer'," +
                    "            } " +
                    "      } ",
                    "      { " +
                    "            '$match' : { " +

                    "                {'merchantId' : ?0} " +

                    "            }" +
                    "      } ",
                    "       { " +
                    "            '$group' : { " +
                    "                '_id' : '$customerId' ,  " +
                    "                'customerName':{ $first: '$customer.name'}, " +
                    "                'lastUpdated' :{ $max: '$updatedDt' } " +
                    "                'msg' :{ $last: '$text' } " +
                    "            } " +
                    "        } ",
                    "        {  " +
                    "            '$project' : { " +
                    "                'customerId':'$_id',  " +
                    "                'merchantId' : '$merchantId',  " +
                    "                'customerName' : '$customerName',  " +
                    "                'lastUpdated' : '$lastUpdated'   " +
                    "                'text' : '$msg'   " +
                    "            }" +
                    "        }   "
    })
    AggregationResults<ChatRes> findMerchantChatRes(String senderId);


    @Aggregation(pipeline = {
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'customerDetails', " +
                    "            localField: 'customerId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'customer'," +
                    "            } " +
                    "      } ",
                    "      { " +
                    "            '$match' : { " +
                    "                '$and' : [ " +
                    "                  {  'customer.name' : ?1 } , {'merchantId' : ?0}  "+


                    "                ]" +
                    "            }" +
                    "      } ",
                    "       { " +
                    "            '$group' : { " +
                    "                '_id' : '$customerId' ,  " +
                    "                'customerName':{ $first: '$customer.name'}, " +
                    "                'lastUpdated' :{ $max: '$updatedDt' } " +
                    "                'msg' :{ $last: '$text' } " +
                    "            } " +
                    "        } ",
                    "        {  " +
                    "            '$project' : { " +
                    "                'customerId':'$_id',  " +
                    "                'merchantId' : '$merchantId',  " +
                    "                'customerName' : '$customerName',  " +
                    "                'lastUpdated' : '$lastUpdated'   " +
                    "                'text' : '$msg'   " +
                    "            }" +
                    "        }   "
    })
    AggregationResults<ChatRes> findMerchantChatRes(String senderId, String customerName);




    @Aggregation(pipeline = {
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'merchantDetails', " +
                    "            localField: 'merchantId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'merchant'," +
                    "            }" +
                    "      } ",
                    "       { " +
                    "            '$match' : { " +
                    "                'customerId' : ?0 " +
                    "            }" +
                    "      } ",
                    "       { " +
                    "            '$group' : { " +
                    "                '_id' : '$merchantId' ,  " +
                    "                'merchantName':{ $first: '$merchant.businessName'}, " +
                    "                'merchantImage':{ $first: '$merchant.businessImagePath'}, " +
                    "                'lastUpdated' :{ $max: '$updatedDt' } " +
                    "                'msg' :{ $last: '$text' } " +
                    "            } " +
                    "        } ",
                    "        {  " +
                    "            '$project' : { " +

                    "                'customerId':'$customerId',  " +
                    "                'merchantId' : '$_id',  " +
                    "                'merchantName' : '$merchantName',  " +
                    "                'merchantImage' : '$merchantImage',  " +
                    "                'lastUpdated' : '$lastUpdated'    " +
                    "                'text' : '$msg'   " +
                    "            }" +
                    "        }   "
    })
    AggregationResults<CustomerChatRes> findCustomerChatRes(String senderId);





    @Aggregation(pipeline = {
            "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'merchantDetails', " +
                    "            localField: 'merchantId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'merchant'," +
                    "            }" +
                    "      } ",
            "       { " +
                    "            '$match' : { " +
                    "                'senderId' : ?0 " +
                    "                '$and' : [" +
                    "                    { 'customerId' : ?0  },  { 'merchant.businessName' : ?1 }"+
                    "                ]" +
                    "            }" +
                    "      } ",
            "       { " +
                    "            '$group' : { " +
                    "                '_id' : '$merchantId' ,  " +
                    "                'merchantName':{ $first: '$merchant.businessName'}, " +
                    "                'merchantImage':{ $first: '$merchant.businessImagePath'}, " +
                    "                'lastUpdated' :{ $max: '$updatedDt' } " +
                    "                'msg' :{ $last: '$text' } " +
                    "            } " +
                    "        } ",
            "        {  " +
                    "            '$project' : { " +

                    "                'customerId':'$customerId',  " +
                    "                'merchantId' : '$_id',  " +
                    "                'merchantName' : '$merchantName',  " +
                    "                'merchantImage' : '$merchantImage',  " +
                    "                'lastUpdated' : '$lastUpdated'   " +
                    "                'text' : '$msg'   " +
                    "            }" +
                    "        }   "
    })
    AggregationResults<CustomerChatRes> findCustomerChatRes(String senderId,   String merchantName);




    @Aggregation(pipeline = {
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'customerDetails', " +
                    "            localField: 'customerId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'customer' " +
                    "            } " +
                    "      } ",
                    "    { " +
                    "        '$unwind': '$customer'" +
                    "     }     ",
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'merchantDetails', " +
                    "            localField: 'merchantId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'merchant'" +
                    "            }" +
                    "      } ",
                    "     { " +
                    "        '$unwind': '$merchant'  " +
                    "     } " ,
                    "      { " +
                    "            '$match' : { " +
                    "                '$and' : [" +
                    "                    {  " +
                    "                        'customerId' : ?0 " +
                    "                    }, " +
                    "                    {  " +
                    "                       'merchantId' : ?1 "+
                    "                    }, " +
                    "                    {  " +
                    "                       'mechantchat' : true "+
                    "                    }  " +
                    "                ]" +
                    "            }" +
                    "      } ",
                    "      { " +
                    "     '$project' : { " +
                    "                'customerId':'$customerId',  " +
                    "                'customerName':'$customer.name',  " +
                    "                'merchantId':'$merchantId',  " +
                    "                'merchantName' : '$merchant.businessName',  " +
                    "                'merchantImagePath' : '$merchant.businessImagePath',  " +
                    "                'sendBy' : '$sendBy',  " +
                    "                'text' : '$text',  " +
                    "                'lastUpdated' : '$createdDt'   " +
                    "                'read' :'$read',   " +
                    "                'delivery' :'$delivery',   " +
                    "            } " +
                    "        } " ,
                    "       { " +
                    "        '$sort' : { 'createdDt':-1 } " +
                    "        } " 

    })
    AggregationResults<ChatRes> findByMerchantChatList(String customerId, String merchantId);



    @Aggregation(pipeline = {
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'customerDetails', " +
                    "            localField: 'customerId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'customer' " +
                    "            } " +
                    "      } ",
                    "    { " +
                    "        '$unwind': '$customer'" +
                    "     }     ",
                    "     { " +
                    "      '$lookup' : {  " +
                    "            from: 'merchantDetails', " +
                    "            localField: 'merchantId' " +
                    "            foreignField: 'userId'," +
                    "            as : 'merchant'" +
                    "            }" +
                    "      } ",
                    "     { " +
                    "        '$unwind': '$merchant'  " +
                    "     } " ,
                    "      { " +
                    "            '$match' : { " +
                    "                '$and' : [" +
                    "                    {  " +
                    "                        'customerId' : ?0 " +
                    "                    }, " +
                    "                    {  " +
                    "                       'merchantId' : ?1 "+
                    "                    }, " +
                    "                    {  " +
                    "                       'customerchat' : true "+
                    "                    }  " +
                    "                ]" +
                    "            }" +
                    "      } ",
                    "      { " +
                    "     '$project' : { " +
                    "                'customerId':'$customerId',  " +
                    "                'customerName':'$customer.name',  " +
                    "                'merchantId':'$merchantId',  " +
                    "                'merchantName' : '$merchant.businessName',  " +
                    "                'merchantImagePath' : '$merchant.businessImagePath',  " +
                    "                'sendBy' : '$sendBy',  " +
                    "                'text' : '$text',  " +
                    "                'lastUpdated' : '$createdDt'   " +
                    "                'read' :'$read',   " +
                    "                'delivery' :'$delivery',   " +
                    "            } " +
                    "        } " ,
                    "       { " +
                    "        '$sort' : { 'createdDt':-1 } " +
                    "        } "

    })
    AggregationResults<ChatRes> findByCustomerChatList(String customerId, String merchantId);


}
