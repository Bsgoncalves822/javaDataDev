package com.bryan.complaints;


import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
public class ComplaintLoader implements CommandLineRunner{

    private static final int BATCH_SIZE = 1000;

    private static final String INSERT_SQL = """
    INSERT INTO complaints (unique_key, created_date, closed_date, agency, complaint_type, descriptor, borough, incident_zip, status )
    VALUES (?,?,?,?,?,?,?,?,?)
    ON CONFLICT (unique_key) DO NOTHING
    """;
    

    @Override
    public void run(String... args) throws Exception {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    




}
