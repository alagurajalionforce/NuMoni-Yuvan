package com.nuMoni.controller;




import com.nuMoni.model.Status;
import com.nuMoni.services.PaymentGatewayService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/api")
public class PaymentGatewayController {

    private static final Logger log = LoggerFactory.getLogger(PaymentGatewayController.class);



    @Autowired
    PaymentGatewayService paymentGatewayService;



    @PostMapping("/auth/payment/KudaAccountNotification")
    public ResponseEntity<?> KudaAccountNotification(@Valid @RequestBody String body ) {


        try {

            log.info("  ####### ");

            log.info(" Kuda Notification RequestBody Payload  ===  " + body);

            paymentGatewayService.saveKudaNotification (body);

            log.info("  #######  ");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ResponseEntity<Status>(new Status("200", "kuda account topup notification received successfully!!!"), HttpStatus.OK);
    }















    // testing Api only
/*



    @PostMapping("/getToken")
    public ResponseEntity<?> getToken() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();;
        return ResponseEntity.ok(paymentGatewayService.getToken());
    }


    @PostMapping("/app/payment/createKudaAccount")
    public ResponseEntity<?> createKudaAccount() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        //paymentGatewayService.checkUSer(userDetails.getUsername());
        paymentGatewayService.getWalletBalance();
        return ResponseEntity.ok("Created");
    }

    @PostMapping("/app/payment/check")
    public ResponseEntity<?> check() {

        String encrypted = "0KsYCTBXabw5hZptfFZ2N9FIRhAlldalEDJy45v1Wnz8/9ZVrBZJXCsf6flotna1nduOnKrOQE3bl5n4JZozGyiashR1+xlyijDB/PbtzPPxE136uXgrDALJq5JcaSoniVzVzGqNuYd/cTYb4wt4VVpKk4hOM87nyaXcy9M7z8JbvJdgPcitkv88CAf5eUqjKO6E5zRQrAHSs9gZExTyBasROOYEefCYnESFiAkJ9E7cDzwi6uOD0LMBm1w/6k/PUNNUN43RtfV5aJ3q8VEYEZF7nqjQScaie+nKFoagE7S0usxjuQlq0u9ds/UZKoRFqxyC/Ro7/ZFonqvie3xlBvykr7dWWD1o2hnWdm/3bVtlIKq7TRDua6YJWdZps5Kx+ogaAZpZgh5gxvl7ljx7aBcQItLoeBMMWM5SZVKLjFr4nPzQ3Rh4KdMpyEDoDoXB6VpghEr/rFwWKfFLWDqgdAa+wqN2oiKDUHuDDyOJBnBnnD47du0izpwVY/8BW6q2yuG1OWtkLym7PgFtfnO25CJvsnagGZRRBQqBGmsVPYWcIaAZRnh9G1Z7xYYTCY5vmwqOESuUV3gM9K1urzXPq5R/aRbraM48tGGPktfYPFARjGIOyVwswUOvoWSLtzkHKuq5QqWsqBj6G1xgGcnYjxEiFD0qOoRojzkPRQVHWj+TNxwrZzO4CVZIaUQZs+APeTTNjjtB7fRrxk5MJV9sN+aLI1jAESIIm7OQKAeTCgFe1ru8x7JoizrvdtzSEuet/IdrLAKsK/WE1Y14BXhDUexUuEtbIaWu7FakLkCm5VOei4+kUiLfG4iX6UV1S9dZ8lvwTAiyWQ/rE/awiupz20YeMSBTQdkmZSxinY5ujv6G2x/yOhyRhkjMrU7jhKHtWszR13pyTOAtPgqH4sen0fZ4n16fMNPwqs5VDL9BPv7yyhhsJ9AtcBiXJfqgZadk" ;

        String decrpt = AesUtil.decryptAES(encrypted, ")KCSWITHC%^$$%@H", "#$%#^%KCSWITC945");

        return ResponseEntity.ok(decrpt);
    }



    @PostMapping("/auth/payment/transactionTest")
    public ResponseEntity<?> KudaAccountNotification(@RequestBody KudaNotificationDTO kudaNotification) {


        try {

            log.info("  ####### ");

            paymentGatewayService.saveKudaNotificationCheck (kudaNotification);

            log.info("  #######  ");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ResponseEntity<Status>(new Status("200", "kuda account topup notification received successfully!!!"), HttpStatus.OK);
    }

    @PostMapping("/auth/payment/checkBalance")
    public ResponseEntity<?> checkBalance() {

        paymentGatewayService.getWalletBalance();
        return ResponseEntity.ok("Created");
    }
*/

}
