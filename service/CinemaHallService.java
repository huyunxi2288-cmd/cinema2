package com.cinema.service;

import com.cinema.dao.CinemaHallDao;
import com.cinema.dto.CinemaHall;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CinemaHallService {
    @Autowired
    private CinemaHallDao cinemaHallDao;

    public List<CinemaHall> getCinemaHalls(int pageNum, int pageSize) {
        return cinemaHallDao.getCinemaHalls((pageNum-1)*pageSize, pageSize);
    }

    // 修复“找不到符号: getCinemaHallById”
    public CinemaHall getCinemaHallById(String id) {
        return cinemaHallDao.getCinemaHallById(id);
    }

    // 修复“找不到符号: updateCinemaHall”
    public void updateCinemaHall(String id, String name, int count, String type) {
        cinemaHallDao.updateCinemaHall(id, name, count, type);
    }

    public void addCinemaHall(String id, String name, int count, String type) {
        cinemaHallDao.addCinemaHall(id, name, count, type);
    }

    public void deleteCinemaHall(String id) {
        cinemaHallDao.deleteCinemaHall(id);
    }
}