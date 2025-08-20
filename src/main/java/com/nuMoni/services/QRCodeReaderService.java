package com.nuMoni.services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.nuMoni.dao.BankInformationRepository;
import com.nuMoni.dao.CustomerDetailsRepository;
import com.nuMoni.dao.MerchantDetailsRepository;
import com.nuMoni.dao.UserRepository;
import com.nuMoni.exception.ResourceNotFoundException;
import com.nuMoni.model.BankInformation;
import com.nuMoni.model.CustomerDetails;
import com.nuMoni.model.MerchantDetails;
import com.nuMoni.model.User;
import com.nuMoni.utils.S3Utill;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Service
public class QRCodeReaderService {

    @Autowired
    UserRepository userRepository;

    @Autowired
    MerchantDetailsRepository merchantRepository;

    @Autowired
    NotificationService notificationService;

    @Autowired
    CustomerDetailsRepository customerDetailsRepository;

    @Autowired
    BankInformationRepository bankInformationRepository;

    @Autowired
    private MongoTemplate mongoTemplate;


    @Autowired
    private S3Utill s3Utill;


    public static void generateQRCodeImage(String text, int width, int height, String filePath)
            throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        Path path = FileSystems.getDefault().getPath(filePath);
        MatrixToImageWriter.writeToPath(bitMatrix, "PNG", path);

    }


    public static byte[] getQRCodeImage(String text, int width, int height) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
        MatrixToImageConfig con = new MatrixToImageConfig(0xFF000002, 0xFFFFC041);

        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream, con);
        byte[] pngData = pngOutputStream.toByteArray();
        return pngData;
    }


    public void qrCode(String username) throws IOException, WriterException {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(user.getId());
        BankInformation bankInformation = getBankInformation(user.getId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            if (merchantDetails.getQrCode() != null && !merchantDetails.getQrCode().isEmpty()) {
            }else {
                String path = "/uploads/" + username;
                File filePath = new File(path);
                if (!filePath.exists()) {
                    filePath.mkdirs();
                }
                String resultFilePath = String.join("/", path, "qrCode.PNG");
                System.out.println("resultFilePath == " + resultFilePath);
                File uploadFile = new File(resultFilePath);
                uploadFile.setWritable(true);
                uploadFile.setReadable(true);
                uploadFile.setExecutable(true);
                String text = "type = Merchant , name = " + merchantDetails.getBusinessName() +" , userId = "+merchantDetails.getId() ;
                if(bankInformation != null) {
                    text =  text + ", accountno = " + bankInformation.getAccountNo() + ", bankname = " + bankInformation.getBankname();
                }
                generateQRCodeImage(text, 250, 250, resultFilePath);
                File findFile = new File(resultFilePath);
                String finalPath = s3Utill.uploadtoS3(findFile);
                merchantDetails.setQrCode(finalPath);
                merchantRepository.save(merchantDetails);
                notificationService.saveNotification(user.getId(), "QR Code generated or refreshed", "Your merchant QR code is ready to receive payments." );
            }
        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public void customerQrCode(String username) throws IOException, WriterException {
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<CustomerDetails> details = customerDetailsRepository.findByUserId(user.getId());
        if (details.isPresent()) {
            CustomerDetails customerDetails = details.get();
            if (customerDetails.getQrCode() != null && !customerDetails.getQrCode().isEmpty()) {
            }else {
                String path = "/uploads/" + username;
                File filePath = new File(path);
                if (!filePath.exists()) {
                    filePath.mkdirs();
                }
                String resultFilePath = String.join("/", path, "qrCode.PNG");
                System.out.println("resultFilePath == " + resultFilePath);
                File uploadFile = new File(resultFilePath);
                uploadFile.setWritable(true);
                uploadFile.setReadable(true);
                uploadFile.setExecutable(true);
                String text = "type = Customer , name = " + customerDetails.getName() + " customerid = "+customerDetails.getId() +" kudanumber = "+customerDetails.getKudaAccountNumber()+" kudaAccountHolderName = "+customerDetails.getKudaAccountHolderName();
                generateQRCodeImage(text, 250, 250, resultFilePath);
                File findFile = new File(resultFilePath);
                String finalPath = s3Utill.uploadtoS3(findFile);
                customerDetails.setQrCode(finalPath);
                customerDetailsRepository.save(customerDetails);
                notificationService.saveNotification(user.getId(), "QR Code generated or refreshed", "Your Customer QR code is ready to receive payments." );

            }

        } else {
            throw new RuntimeException("Merchant not Found");
        }
    }


    public String downloadFile(String username, HttpServletResponse response) throws IOException, WriterException {
        qrCode(username);
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<MerchantDetails> details = merchantRepository.findByUserId(user.getId());
        if (details.isPresent()) {
            MerchantDetails merchantDetails = details.get();
            if (merchantDetails.getQrCode() != null && !merchantDetails.getQrCode().isEmpty()) {
                String path = merchantDetails.getQrCode();
                System.out.println("path == " + path);
                return  s3Utill.getImageUrl(path);

            } else {
                return null;
            }
        } else {
            return null;
        }
    }



    public String customerQrDownloadFile(String username, HttpServletResponse response) throws IOException, WriterException {
        customerQrCode(username);
        User user = userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + username));
        Optional<CustomerDetails> details = customerDetailsRepository.findByUserId(user.getId());
        if (details.isPresent()) {
            CustomerDetails customerDetails = details.get();
            if (customerDetails.getQrCode() != null && !customerDetails.getQrCode().isEmpty()) {
                String path = customerDetails.getQrCode();
                 return  s3Utill.getImageUrl(path);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }


    public BankInformation getBankInformation(String merchantId) {
        Query query = new Query();
        query.addCriteria(Criteria.where("merchantId").is(merchantId));
        query.with(Sort.by(Sort.Direction.DESC, "createdAt"));
        query.limit(1);
        BankInformation bankInformation = mongoTemplate.findOne(query, BankInformation.class);
        return bankInformation;
    }

}
