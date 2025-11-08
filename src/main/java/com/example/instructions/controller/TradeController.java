package com.example.instructions.controller;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.service.TradeService;
import com.example.instructions.util.TradeTransformer;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/trades")
public class TradeController {

    private final TradeService tradeServie;
    private final ObjectMapper objectMapper;

    public TradeController(TradeService tradeServie, ObjectMapper objectMapper) {
        this.tradeServie = tradeServie;
        this.objectMapper = objectMapper;
    }

    /**
     * POST /trades/upload — accepts .csv or .json file
     * CSV headers: account_number,security_id,trade_type,amount,timestamp
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String upload(@RequestParam("file") @NotNull MultipartFile file) throws Exception {
        String name = (file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename()).toLowerCase();
        if (name.endsWith(".csv")) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                CSVParser parser = CSVFormat.DEFAULT
                        .withFirstRecordAsHeader()
                        .withIgnoreEmptyLines()
                        .withIgnoreSurroundingSpaces()
                        .parse(reader);
                for (CSVRecord r : parser) {
                    CanonicalTrade c = TradeTransformer.toCanonical(
                            r.get("account_number"),
                            r.get("security_id"),
                            r.get("trade_type"),
                            new BigDecimal(r.get("amount")),
                            Instant.parse(r.get("timestamp"))
                    );
                    tradeServie.processCanonical(c);
                }
            }
            return "CSV processed";
        } else if (name.endsWith(".json")) {
            List<CanonicalTrade> items = objectMapper.readValue(
                    file.getInputStream(), new TypeReference<List<CanonicalTrade>>() {});
            items.forEach(tradeServie::processCanonical);
            return "JSON processed";
        } else {
            throw new IllegalArgumentException("Unsupported file type: " + name);
        }
    }

    /** POST /trades — single canonical trade */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public String post(@RequestBody @Valid CanonicalTrade trade) {
        tradeServie.processCanonical(trade);
        return "Accepted";
    }

    /** POST /trades/batch — array of canonical trades */
    @PostMapping(value = "/batch", consumes = MediaType.APPLICATION_JSON_VALUE)
    public String postBatch(@RequestBody @Valid List<CanonicalTrade> trades) {
        trades.forEach(tradeServie::processCanonical);
        return "Accepted batch=" + trades.size();
    }

    /** GET /trades/audit — view in-memory audit/retry store */
    @GetMapping("/audit")
    public Map<String, ?> audit() {
        return tradeServie.getAuditStore();
    }
}

