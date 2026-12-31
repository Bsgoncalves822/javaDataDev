package com.bryan.complaints;


import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;


import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ComplaintLoader implements CommandLineRunner{

    private static final int BATCH_SIZE = 1000;

    private static final String INSERT_SQL = """
    INSERT INTO complaints (unique_key, created_date, closed_date, agency, complaint_type, descriptor, borough, incident_zip, status )
    VALUES (?,?,?,?,?,?,?,?,?)
    ON CONFLICT (unique_key) DO NOTHING
    """;

    private final JdbcTemplate jdbc;

    public ComplaintLoader(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) throws Exception {
        if(args.length == 2 && args[0].equals("load")){
            load(Path.of(args[1]));
        }
    }

    private void load(Path file) throws Exception{

        long start = System.currentTimeMillis();
        int read = 0; 
        int skipped = 0;
        List<Object[]> batch = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).get();

        try(Reader reader = Files.newBufferedReader(file);
            CSVParser parser = format.parse(reader)){
                for(CSVRecord line : parser){
                    read++;
                    Object[] row = toRow(line);
                    if(row==null){
                        skipped++;
                        continue;
                    }
                    batch.add(row);
                    if(batch.size() == BATCH_SIZE){
                        jdbc.batchUpdate(INSERT_SQL, batch);
                        batch.clear();
                }
            }
        }

        if(!batch.isEmpty()){
            jdbc.batchUpdate(INSERT_SQL,batch);
        }

        long seconds = (System.currentTimeMillis()-start)/1000;
        System.out.println("Read "+ read + " rows, skipped  "+  skipped + " bad rows, took "+ seconds + "s" );
    }
    

    private Object[] toRow(CSVRecord line){

        String key = ComplaintCleaner.clean(line.get("unique_key"));
        LocalDateTime created = ComplaintCleaner.parseDate(line.get("created_date"));
        String type = ComplaintCleaner.clean(line.get("complaint_type"));

        if(key == null || created == null || type == null){
            return null;
        }

        return new Object[]{
            Long.parseLong(key), 
            created, 
            ComplaintCleaner.parseDate(line.get("closed_date")), 
            ComplaintCleaner.clean(line.get("agency")), 
            type, 
            ComplaintCleaner.clean(line.get("descriptor")), 
            ComplaintCleaner.cleanBorough(line.get("borough")),
            ComplaintCleaner.clean(line.get("incident_zip")),
            ComplaintCleaner.clean(line.get("status"))}
            ;
        }

    
    }




}
