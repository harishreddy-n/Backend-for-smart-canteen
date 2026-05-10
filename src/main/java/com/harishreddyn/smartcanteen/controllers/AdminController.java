package com.harishreddyn.smartcanteen.controllers;

import com.harishreddyn.smartcanteen.services.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(
                adminService.getDashboard()
        );
    }

    @GetMapping("/cooking-plan")
    public ResponseEntity<Map<String, Object>> getCookingPlan() {
        return ResponseEntity.ok(
                adminService.generateCookingPlan()
        );
    }

    @GetMapping("/waste")
    public ResponseEntity<Map<String, Object>> getWasteAnalysis() {
        return ResponseEntity.ok(
                adminService.analyzeWaste()
        );
    }
}