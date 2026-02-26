package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.StudentDTO.*;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.StuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/student")
@Validated
public class StuController {

    @Autowired
    private StuService stuService;
    @PostMapping("/getList")
    @RequireAuth
    public ResponseResult getList(@RequestHeader("Authorization") String authHeader, @RequestBody StuListDTO listDTO) {
        try {
            return stuService.getStuList(listDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }


    //新增订单
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult add(@RequestHeader("Authorization") String authHeader, @RequestBody StuAddDTO addDTO) {
        try {
            return stuService.addStudent(addDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //编辑订单
    @PatchMapping("/update")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader, @RequestBody StuUpdateDTO updateDTO) {

        try {
            return stuService.updateStudent(updateDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    // 删除学生（支持批量）
    @DeleteMapping("/delete")
    @RequireAuth
    public ResponseResult delete(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody List<Long> ids) {
        try {
            return stuService.deleteStudents(ids);
        } catch (Exception e) {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    //注册
    @PostMapping("/register")
    public ResponseResult register(@RequestBody StuRegisterDTO request) {
        return stuService.register(request.getStudentName(), request.getAccount(), request.getPassword());
    }

    @GetMapping("/list-simple")
    public ResponseResult getSimpleStudentList() {
        List<Student> students = stuService.list();
        // 可以只返回必要字段，如 id, name, number
        return ResponseResult.okResult(students);
    }


}
