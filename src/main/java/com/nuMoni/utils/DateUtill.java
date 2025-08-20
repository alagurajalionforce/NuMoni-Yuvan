package com.nuMoni.utils;

import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.endpoints.internal.Value;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

@Component
public class DateUtill {

    static final String DATEFORMAT = "MM/dd/yyyy HH:mm:ss";

    public String getDateTOStringWk(Date date) {
        String result = null;
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC")); // ✅ Use UTC timezone
        if (date != null) {
            try {
                result = formatter.format(date);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }


    public Date getStringTODateWk(String date) {

        Date result = null;
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC")); // ✅ Parse as UTC
        if (date != null) {
            try {
                result = formatter.parse(date);
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public String getDateTODateTimeStringWk(Date date) {
        String result = null;
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        dateTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC")); // ✅ Use UTC timezone

        if (date != null) {
            try {
                result = dateTimeFormatter.format(date);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }


    public String getLocalDateTOString(LocalDate date) {
        String result = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

        if (date != null) {
            try {
                result = formatter.format(date);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public LocalDate getStringTOLocalDate(String date) {
        LocalDate result = null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        if (date != null) {
            try {

                result = LocalDate.parse(date, formatter);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }

    public Date getStringTODateWkWithStartTime(String date) {
        System.out.println("date=====" + date);
        Date result = null;
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC")); // ✅ Parse as UTC
        if (date != null) {
            try {
                result = getDateWithStartTime(formatter.parse(date));
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
        System.out.println("result=====" + result);
        return result;
    }


    private Date getDateWithStartTime(Date date) {
        Calendar calendar = GregorianCalendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public Date getStringTODateWkWithEndTime(String date) {

        Date result = null;
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy");
        formatter.setTimeZone(TimeZone.getTimeZone("UTC")); // ✅ Parse as UTC
        if (date != null) {
            try {
                result = getDateWithEndTime(formatter.parse(date));

            } catch (ParseException e) {
                throw new RuntimeException(e);
            }
        }
        return result;
    }


    private Date getDateWithEndTime(Date date) {
        Calendar calendar = GregorianCalendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }


    public Date getNgDateWithTime() {

        ZonedDateTime currentDateTime = ZonedDateTime.now();
        ZoneId nigeriaTimeZone = ZoneId.of("Africa/Niamey");
        ZonedDateTime nigeriaDateTime = currentDateTime.withZoneSameInstant(nigeriaTimeZone);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATEFORMAT);
        String dateTime = formatter.format(nigeriaDateTime);
        System.out.println("----------------------------");
        System.out.println(" datetime = " + formatter.format(nigeriaDateTime));
        System.out.println("----------------------------");
        Date dateToReturn = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATEFORMAT);
        try {
            dateToReturn = (Date) dateFormat.parse(dateTime);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        System.out.println("----------------------------");
        System.out.println(" dateToReturn = " + dateToReturn);
        System.out.println("----------------------------");
        return dateToReturn;
    }


    public Date getNGDate() {
        Date date = null;
        SimpleDateFormat dateTimeFormatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        dateTimeFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            String dateTime = dateTimeFormatter.format(new Date());
            date = (Date) dateTimeFormatter.parse(dateTime);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date;
    }


}
