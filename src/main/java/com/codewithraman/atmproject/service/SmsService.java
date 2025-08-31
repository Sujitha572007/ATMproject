package com.codewithraman.atmproject.service;

import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.twilio.Twilio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class SmsService {

    private static final Logger logger = LoggerFactory.getLogger(SmsService.class);

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.from-phone}")
    private String fromPhone;

    public void sendOtp(String toPhone, String messageBody) {
        try {
            Twilio.init(accountSid, authToken);

            Message message = Message.creator(
                    new PhoneNumber(toPhone),
                    new PhoneNumber(fromPhone),
                    messageBody
            ).create();

            logger.info("OTP SMS sent. SID: {}", message.getSid());

        } catch (Exception ex) {
            logger.error("Failed to send OTP via Twilio. Check geo permissions or trial limits.", ex);
            throw ex; // Rethrow so controller can handle
        }
    }
    public void sendTxn(String toPhone, String messageBody) {
        try {
            Twilio.init(accountSid, authToken);

            Message message = Message.creator(
                    new PhoneNumber(toPhone),
                    new PhoneNumber(fromPhone),
                    messageBody
            ).create();

            logger.info("Transaction SMS sent. SID: {}", message.getSid());

        } catch (Exception ex) {
            logger.error("Failed to send transaction SMS via Twilio.", ex);
            throw ex;
        }
    }

}