package com.cinema.controller;

import com.cinema.dto.CinemaSession;
import com.cinema.service.CinemaSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cinemaSession")
public class CinemaSessionController {

    @Autowired
    private CinemaSessionService cinemaSessionService;

    @GetMapping("/list")
    public List<Map<String, Object>> list(@RequestParam int pageNum, @RequestParam int pageSize) {
        return cinemaSessionService.getSessionsForTable(pageNum, pageSize);
    }

    @PostMapping("/add")
    public String add(@RequestBody CinemaSession session) {
        return cinemaSessionService.addCinemaSession(session);
    }

    @DeleteMapping("/delete/{sessionId}")
    public String delete(@PathVariable String sessionId) {
        cinemaSessionService.deleteCinemaSession(sessionId);
        return "success";
    }
}