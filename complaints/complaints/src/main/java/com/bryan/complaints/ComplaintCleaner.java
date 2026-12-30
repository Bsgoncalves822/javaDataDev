package com.bryan.complaints;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class ComplaintCleaner {

    public static String clean(String value){
        
        if(value == null || value.isBlank()){
            return null;
        }
        
        return value.trim();
    }


    public static String cleanBorough(String value){
        return ""; 
    }

    public static LocalDateTime parseDate(String value){
        return null;

    }


    
}
