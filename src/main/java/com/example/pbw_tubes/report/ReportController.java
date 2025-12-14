package com.example.pbw_tubes.report;
// INI KHUSUS BUAT SI REPORT HTML AJA
import com.example.pbw_tubes.dto.MemeDto;
import com.example.pbw_tubes.memes.MemeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    @Autowired
    private MemeService memeService;

    // endpoint yang dipanggil frontend: fetch("api/report")
    @GetMapping
    public ResponseEntity<List<MemeDto>> getTop10Report() {
        List<MemeDto> topMemes = memeService.getTop10Memes();
        return ResponseEntity.ok(topMemes);
    }
}