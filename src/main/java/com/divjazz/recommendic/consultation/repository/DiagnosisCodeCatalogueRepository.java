package com.divjazz.recommendic.consultation.repository;

import com.divjazz.recommendic.consultation.model.DiagnosisCode;
import com.divjazz.recommendic.global.SqlQueryLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DiagnosisCodeCatalogueRepository {
    private static final String PATH_TO_GET_ICD10CATALOGUE_SEARCH =
            "diagnosis/searchICD10Catalogue";
    private final JdbcClient jdbcClient;
    private final SqlQueryLoader sqlQueryLoader;
    private final ObjectMapper objectMapper;


    public List<DiagnosisCode> searchDiagnosisCodeForICD10(String searchTerm) {
        String sql = sqlQueryLoader.load(PATH_TO_GET_ICD10CATALOGUE_SEARCH);
        return jdbcClient
                .sql(sql)
                .query(this::mapRowToDiagnosisCode).list();
    }

    private DiagnosisCode mapRowToDiagnosisCode(ResultSet rs, int rowNumber) throws SQLException {
        String code = rs.getString("sub_code");
        String domain = rs.getString("domain");
        String definition = rs.getString("definition");
        String refUrl = rs.getString("ref_url");

        String reason = rs.getString("reason");
        return DiagnosisCode.builder()
                .codingSystem("icd10")
                .definition(definition)
                .code(code)
                .domain(domain)
                .refUrl(refUrl)
                .build();
    }
}
