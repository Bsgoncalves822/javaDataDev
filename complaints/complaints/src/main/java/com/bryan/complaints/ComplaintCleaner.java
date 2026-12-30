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
       String borough = clean(value);
       if(borough == null || borough.equalsIgnoreCase("Unspecified")){
        return null;
       }
        return borough.toUpperCase(); 
    }

    public static LocalDateTime parseDate(String value){
        String text = clean(value);
        if(text == null){
            return null;
        }
        
        try{
            return LocalDateTime.parse(text);
        } catch (DateTimeParseException e){
            return null;

        }

    }


    
}
