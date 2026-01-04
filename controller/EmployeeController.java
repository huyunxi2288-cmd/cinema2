package com.cinema.controller;

import com.cinema.dto.Employee;
import com.cinema.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @PostMapping("/register")
    public String register(@RequestBody Employee employee) {
        employeeService.register(employee);
        return "注册成功";
    }


    // 登录接口
    @PostMapping("/login")
    public Object login(@RequestBody Employee loginReq) { // 💡 接收前端 JSON
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        try {
            // 调用 Service 进行查询
            Employee employee = employeeService.login(loginReq.getPhone(), loginReq.getPassword());

            if (employee != null) {
                response.put("success", true);
                response.put("message", "登录成功");
                response.put("data", employee); // 💡 将包含编号、姓名的对象传回前端
                return response;
            } else {
                response.put("success", false);
                response.put("message", "手机号或密码错误");
                return response;
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "系统错误：" + e.getMessage());
            return response;
        }
    }
}
