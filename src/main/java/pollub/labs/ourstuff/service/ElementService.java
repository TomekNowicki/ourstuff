package pollub.labs.ourstuff.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.vaadin.flow.component.html.Div;
import com.google.i18n.phonenumbers.NumberParseException;

@Service
public class ElementService {

    public Div noElement() {

        var div = new Div();
        div.setSizeUndefined();
        div.setVisible(false);
        return div;
    }

    public boolean isPhoneNumberCorrect(String phoneNumber) {
        var phoneUtil = PhoneNumberUtil.getInstance();

        try{
            var parsedNumber = phoneUtil.parse(phoneNumber, null);
            if(!phoneUtil.isPossibleNumber(parsedNumber)) return false;
            if(!phoneUtil.isValidNumber(parsedNumber)) return false;
            return true;
        } catch(NumberParseException ex) {
            return false;
        }
    }

    public String formatPhoneNumber(String phoneNumber) {

        var phoneUtil = PhoneNumberUtil.getInstance();

        try{
            var parsedNumber = phoneUtil.parse(phoneNumber, null);
            var formatedNumber = phoneUtil.format(
                parsedNumber,
                PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL
            );            
            return formatedNumber;
        } catch(NumberParseException ex) {
            return "";
        }
    }

    public String formatPhoneNumberWithCountry(String phoneNumber) {

        var phoneUtil = PhoneNumberUtil.getInstance();

        try{
            var parsedNumber = phoneUtil.parse(phoneNumber, null);
            var formatedNumber = phoneUtil.format(
                parsedNumber,
                PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL
            );
            var countryCode = phoneUtil.getRegionCodeForNumber(parsedNumber);
            return formatedNumber + " (" + countryCode + ")";
        } catch(NumberParseException ex) {
            return "";
        }
    }

    public Instant localDateToInstant(LocalDate localDate) {
        
        return localDate
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();
    }

    public LocalDate instantToLocalDate(Instant instant) {
        
        return LocalDateTime
                .ofInstant(instant, ZoneId.systemDefault())
                .toLocalDate();
    }

    public String formatInstant(Instant instant, String pattern) {
        
        if (instant == null) return "";
        
        var formatter = DateTimeFormatter
                         .ofPattern(pattern)
                         .withZone(ZoneId.systemDefault());
        
        return formatter.format(instant);
    }
        
    public LocalDateTime instantToLocalDateTime(Instant instant) {
        
        if (instant == null) return null;
        
        return LocalDateTime
            .ofInstant(instant, ZoneId.systemDefault());
    }
}