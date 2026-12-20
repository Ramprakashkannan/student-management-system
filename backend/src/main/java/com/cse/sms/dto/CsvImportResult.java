package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Safe summary returned after a CSV import. No row data is echoed back. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CsvImportResult {

    private int imported;
    private int skipped;
    private List<String> errors;
}
