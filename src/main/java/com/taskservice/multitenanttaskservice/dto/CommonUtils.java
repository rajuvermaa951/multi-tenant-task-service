package com.taskservice.multitenanttaskservice.dto;

import com.google.gson.Gson;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CommonUtils {
    public static final String dateTimeFormat = "dd/MM/yyyy hh:mm a";
    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final SimpleDateFormat DDMMYYYYhhmma_SDF = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
    public static final SimpleDateFormat DDMMYYYY_SDF = new SimpleDateFormat("dd/MM/yyyy");
    
    
    public static final ObjectMapper objectMapper = new ObjectMapper();
    
    private static final Gson gson = new Gson();
    
    public static <T> T extractData(String response, Class<T> clazz) {
        try {
            CommonResponse<?> raw =
                    objectMapper.readValue(response, CommonResponse.class);
            
            // Check API status
            if (raw == null || !"1".equals(raw.getStatus())) {
                throw new RuntimeException("API Error: " + raw.getMessage());
            }
            
            // Check data
            if (raw.getData() == null) {
                throw new RuntimeException("Response data is null");
            }
            
            // Convert safely
            return objectMapper.convertValue(raw.getData(), clazz);
            
        } catch (Exception e) {
            
            throw new RuntimeException("Failed to extract data: " + e.getMessage(), e);
        }
    }
    public static <T> String getStringValueFromObject(T obj, Function<T, ?> getter) {
        if (obj == null) {
            return "";
        }
        
        Object value = getter.apply(obj);
        return value != null ? value.toString() : "";
    }
    
    public static String getDateStringInDateFormat(Date date) {
        
        if(date == null) {
            return "";
        }
        
        try {
            
            return DDMMYYYY_SDF.format(date);
            
        } catch (Exception e) {
            return "";
        }
    }
    
    public static String prepareJsonPayload(Object payload)
    {
        if(payload == null)
        {
            return null;
        }
        return gson.toJson(payload);
    }
    
    public static void print(String string, String sql) {
        // TODO Auto-generated method stub
    }
    public static boolean isValidNumber(String value) {
        
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        try {
            new BigDecimal(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    public static Double roundDouble(Double value)
    {
        try {
            if(value == null)
            {
                return null;
            }
            return Math.round(value * 100.0 )/ 100.0;
        }
        catch(Exception e)
        {
            return 0.0;
        }
    }
    
    public static String replaceMultipleWhiteSpace(String str) {
        return str == null ? null : str.trim().replaceAll("\\s+", " ");
    }
    public static boolean isAfterToday(Date date)
    {
        Date today = getTodayMidNightDate();
        return date.after(today);
    }
    
    public static boolean isBeforeToday(Date date)
    {
        Date today = getTodayMidNightDate();
        return date.before(today);
    }
    
    public static boolean isNullOrBlank(String str) {
        return str == null || str.isBlank();
    }
    
    public static boolean isValidDoubleValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    // Safe parse for BigDecimal (FINANCIAL LOGIC)
    public static BigDecimal safeParseBigDecimal(Object value) {
        
        if (value == null) {
            return BigDecimal.ZERO;
        }
        
        try {
            BigDecimal bd = new BigDecimal(value.toString().trim());
            
            // Prevent negative money
            if (bd.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            
            return bd.setScale(2, RoundingMode.HALF_UP);
            
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    
    public static boolean isValidDoubleValueGreaterThanZero(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        try {
            Double doubleValue=	Double.parseDouble(value) ;
            
            return doubleValue > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    public static boolean isValidLongValueGreaterThanZero(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        
        try {
            Long longValue=	Long.parseLong(value) ;
            
            return longValue > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    public static String generateRandomNo(int n) {
        Random rnd = new Random();
        int number = rnd.nextInt((int) Math.pow(10, n) - 1);
        return String.format("%0" + n + "d", number);
    }
    
    public static Date addMinutesToDate(int minutes, Date date) {
        return new Date(date.getTime() + TimeUnit.MINUTES.toMillis(minutes));
    }
    
    public static void trimStringValues(Object model) {
        for (Field field : model.getClass().getDeclaredFields()) {
            try {
                field.setAccessible(true);
                Object value = field.get(model);
                if(value == null) {
                    continue;
                }
                if (value instanceof String) {
                    String trimmed = (String) value;
                    field.set(model, trimmed.trim());
                }
            } catch (Exception e) {
            }
        }
    }
    
    
    public static String rand(double lower, double upper, int decimalPlaces) {
        double result = lower + (Math.random() * (upper - lower));
        return String.format("%." + decimalPlaces + "f", result);
    }
    
    public static Date getDate(String strDate, String dateFormat) {
        SimpleDateFormat formatter =  null;
        if(dateTimeFormat.equals(dateFormat)) {
            formatter = DDMMYYYYhhmma_SDF;
        } else if(DATE_FORMAT.equals(dateFormat)) {
            formatter = DDMMYYYY_SDF;
        } else {
            formatter =  new SimpleDateFormat(dateFormat);
        }
        try {
            return isNullOrBlank(strDate) ? null : formatter.parse(strDate);
        } catch (Exception e) {
            return null;
        }
    }
    
    public static String getDateString(Date date, String format) {
        if (date == null) {
            //return null;
            return "";
        }
        String dateFormat = format == null ? dateTimeFormat: format;
        SimpleDateFormat formatter =  null;
        if(dateTimeFormat.equals(dateFormat)) {
            formatter = DDMMYYYYhhmma_SDF;
        } else if(DATE_FORMAT.equals(dateFormat)) {
            formatter = DDMMYYYY_SDF;
        } else {
            formatter =  new SimpleDateFormat(dateFormat);
        }
        try {
            return formatter.format(date);
        } catch (Exception e) {
            //return null;
            return "";
        }
    }
    
    public static Date getTodayMidNightDate() {
        String todayDate = getDateString(new Date(), DATE_FORMAT);
        return getDate(todayDate, DATE_FORMAT);
    }
    
    public static Date getTommorrowMidNightDate() {
        Date todayMidNightDate = getTodayMidNightDate();
        return new Date(todayMidNightDate.getTime() + TimeUnit.DAYS.toMillis(1));
    }
    // date fix
    public static Date getDate(String dateStr) {
        SimpleDateFormat inputFormat = DDMMYYYYhhmma_SDF;
        try {
            return isNullOrBlank(dateStr) ? null : inputFormat.parse(dateStr);
        } catch (Exception e) {
            return null;
        }
    }
    
    public static String trimToLength(String input, int maxLength) {
        if (input == null) {
            return null;
        }
        if (input.length() <= maxLength) {
            return input;
        }
        return input.substring(0, maxLength) + "...";
    }
    public static boolean isToday(Date date) {
        if (date == null) {
            return false;
        }
        // Get today's date without time
        LocalDate today = LocalDate.now();
        LocalDate dateToCheck = LocalDate.ofInstant(date.toInstant(), java.time.ZoneId.systemDefault());
        return today.isEqual(dateToCheck);
    }
    
    
    // end time of the date so that all results can be included
    public static Date getEndOfDay(Date date) {
        
        if (date == null) {
            return null;
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        
        return cal.getTime();
    }
    
    public static int safeParseInt(Object value) {
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    public static boolean isNullOrEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }
    
    public static String safeParseString(Object value) {
        if (value == null) {
            return "";
        }
        String str = value.toString().trim();
        return str.isEmpty() ? "" : str;
    }
    
    public static long safeParseLong(Object value) {
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(value.toString().trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
    public static double safeParseDouble(Object value)
    {
        if(value == null)
        {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.toString().trim());
        }catch(Exception e)
        {
            return 0.0;
        }
    }
    public static Double parseGstRate(String gstRateStr) {
        try {
            return Double.parseDouble(gstRateStr);
        } catch (Exception e) {
            return null;
        }
    }
    
    public static <T, K> Map<K, T> convertListToMap(
            List<T> list,
            Function<T, K> keyExtractor
    ) {
        
        if (list == null || list.isEmpty()) {
            return Collections.emptyMap();
        }
        
        return list.stream()
                .collect(Collectors.toMap(
                        keyExtractor,
                        Function.identity(),
                        (e1, e2) -> e1
                ));
    }
    public static <T, K> Map<K, List<T>> prepareMapGroupingBy(
            List<T> list,
            Function<T, K> keyExtractor
    ) {
        
        if (list == null || list.isEmpty()) {
            return Collections.emptyMap();
        }
        
        return list.stream()
                .collect(Collectors.groupingBy(keyExtractor));
    }
    
    public static <T, R> Set<R> extractIds(List<T> list, Function<T, R> mapper) {
        if (list == null || list.isEmpty()) {
            return new HashSet<>();
        }
        
        return list.stream()
                .map(mapper)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
    
}
