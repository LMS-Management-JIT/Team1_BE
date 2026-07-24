package com.lms.backend.controller;

import com.lms.backend.entity.RankEntity;
import com.lms.backend.repository.RankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/ranks")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class RankController {

    private final RankRepository rankRepository;

    @GetMapping("/leaderboard")
    public ResponseEntity<List<RankEntity>> getLeaderboard() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(rankRepository.getLeaderboard());
    }

    @PostMapping
    public ResponseEntity<String> addRankData(@RequestBody RankEntity request) throws ExecutionException, InterruptedException {
        String id = rankRepository.saveRank(request);
        return ResponseEntity.ok("Đã lưu thành công với ID: " + id);
    }

    @PutMapping("/student/{studentId}/add-xp")
    public ResponseEntity<Void> addXp(
            @PathVariable String studentId,
            @RequestParam int xp,
            @RequestParam(required = false) String sourceId) throws Exception {

        rankRepository.addXp(studentId, xp, sourceId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/migrate-student-names")
    public ResponseEntity<Map<String, Object>> migrateStudentNames() throws Exception {
        int fixedCount = rankRepository.migrateLegacyStudentNames();
        return ResponseEntity.ok(Map.of(
                "message", "Đã sửa " + fixedCount + " bản ghi",
                "fixedCount", fixedCount
        ));
    }
}
