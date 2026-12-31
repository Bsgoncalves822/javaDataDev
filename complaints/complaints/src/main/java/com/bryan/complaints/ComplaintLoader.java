package com.bryan.complaints;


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
        throw new UnsupportedOperationException("Not supported yet.");
    }
    




}
