package com.cinema.controller;

import com.cinema.dto.CinemaHall;
import com.cinema.service.CinemaHallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cinemaHall")
public class CinemaHallController {
    @Autowired
    private CinemaHallService cinemaHallService;

    @GetMapping("/list")
    public List<CinemaHall> list(@RequestParam int pageNum, @RequestParam int pageSize) {
        return cinemaHallService.getCinemaHalls(pageNum, pageSize);
    }

    @PostMapping("/add")
    public String add(@RequestBody CinemaHall ch) {
        // 修改这里的调用方式，确保参数对齐
        cinemaHallService.addCinemaHall(ch.getCinemaHallId(), ch.getCinemaHallName(), ch.getSeatCount(), ch.getScreenType());
        return "success";
    }

    @PutMapping("/update/{id}")
    public String update(@PathVariable String id, @RequestBody CinemaHall ch) {
        cinemaHallService.updateCinemaHall(id, ch.getCinemaHallName(), ch.getSeatCount(), ch.getScreenType());
        return "success";
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable String id) {
        cinemaHallService.deleteCinemaHall(id);
        return "success";
    }
}
