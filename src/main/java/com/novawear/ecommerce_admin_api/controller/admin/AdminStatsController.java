package com.novawear.ecommerce_admin_api.controller.admin;

import com.novawear.ecommerce_admin_api.dto.common.ApiResponse;
import com.novawear.ecommerce_admin_api.dto.stats.StatsResponse;
import com.novawear.ecommerce_admin_api.service.StatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Stats", description = "Statistics (ADMIN only)")
public class AdminStatsController {

    private final StatsService statsService;

    @GetMapping("/revenue")
    @Operation(summary = "Get revenue and top products")
    public ResponseEntity<ApiResponse<StatsResponse>> getStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        StatsResponse stats = statsService.getStats(from, to);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
