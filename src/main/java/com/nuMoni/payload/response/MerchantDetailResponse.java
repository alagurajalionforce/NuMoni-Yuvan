package com.nuMoni.payload.response;

import com.nuMoni.dto.DealsDTO;
import com.nuMoni.model.BankInformation;
import com.nuMoni.model.MerchantLocation;
import com.nuMoni.model.Review;
import com.nuMoni.model.Wallet;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;

@Getter
@Setter
public class MerchantDetailResponse {

	private String merchantId;
	private String image;

	private String merchantName;
	private String businessImagePath;
	private String businessPhoneNo;
	private String businessEmail;
	private String qrCode;
	private String idCardNo;
	private String nationalIdCardNo;
	private Boolean registeredBusiness;
	private String businessReqNo;
	private String spendMinimumAmount;
	private Boolean sellOffline;
	private String cacDocumentPath;
	private Boolean verifiedNin ;
	private Boolean verifiedTin ;
	private Boolean verifiedCac;
	private String reqCertificatePath;
	private String tinNo;
	private String tinPath;
	private String menuPath;
	private UserDTO userInformation;
	private String menu;
	private String status;
	private double averageRating;
	private long numberOfReviews;
	private List<Review> reviews;
	private String description;
	private List<MerchantLocation> locations;
	private List<BankInformation> bankInformation;
	private List<DealsDTO> deals;
	private Double percentage=0.0;

	private Wallet wallet ;

}
