package com.lms.backend.controller;

import com.lms.backend.entity.RankEntity;
import com.lms.backend.repository.RankRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutionException;

@RestController
@RequestMapping("/api/ranks")
@CrossOrigin(origins = "http://localhost:5173")
@RequiredArgsConstructor
public class RankController {

    private final RankRepository rankRepository;

    // API CHO FRONTEND LẤY BẢNG XẾP HẠNG
    @GetMapping("/leaderboard")
    public ResponseEntity<List<RankEntity>> getLeaderboard() throws ExecutionException, InterruptedException {
        return ResponseEntity.ok(rankRepository.getLeaderboard());
    }

    // API ĐỂ BẠN TEST BƠM DỮ LIỆU TỪ FILE HTTP
    @PostMapping
    public ResponseEntity<String> addRankData(@RequestBody RankEntity request) throws ExecutionException, InterruptedException {
        String id = rankRepository.saveRank(request);
        return ResponseEntity.ok("Đã lưu thành công với ID: " + id);
    }
    // API ĐỂ FRONTEND GỌI KHI MUỐN CỘNG ĐIỂM
    // BỔ SUNG REQUEST PARAM: sourceId
    @PutMapping("/student/{studentId}/add-xp")
    public ResponseEntity<Void> addXp(
            @PathVariable String studentId,
            @RequestParam int xp,
            @RequestParam(required = false) String sourceId) throws Exception {

        rankRepository.addXp(studentId, xp, sourceId);
        return ResponseEntity.ok().build();
    }
}
    