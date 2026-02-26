package com.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.StudentDTO.StuAddDTO;
import com.system.dto.StudentDTO.StuListDTO;
import com.system.dto.StudentDTO.StuUpdateDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Student;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.StuMapper;
import com.system.service.StuService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.JwtUtil;
import com.system.utils.Md5Util;
import com.system.utils.RedisCache;
import com.system.vo.PageVo;
import com.system.vo.StuVO.StuVoList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class StuServiceImpl extends ServiceImpl<StuMapper, Student> implements StuService {
    @Autowired
    private StuMapper stuMapper;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private RedisCache redisCache;
    @Override
    public ResponseResult getStuList(StuListDTO stuListDTO) {
        Integer currentPage = stuListDTO.getPageNum() != null ? stuListDTO.getPageNum() : 1;
        Integer pageSize = stuListDTO.getPageSize() != null ? stuListDTO.getPageSize() : 10;

        var filter = stuListDTO.getFilterForm();
        Page<Student> page = new Page<>(currentPage, pageSize);

        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(filter.getCollege())) {
            queryWrapper.like(Student::getCollege, filter.getCollege().trim());
        }
        if (StringUtils.hasText(filter.getMajor())) {
            queryWrapper.like(Student::getMajor, filter.getMajor().trim());
        }
        if (StringUtils.hasText(filter.getClassName())) {
            queryWrapper.like(Student::getClassName, filter.getClassName().trim());
        }
        if (StringUtils.hasText(filter.getStudentNumber())) {
            queryWrapper.like(Student::getStudentNumber, filter.getStudentNumber().trim());
        }
        if (StringUtils.hasText(filter.getStudentName())) {
            queryWrapper.like(Student::getStudentName, filter.getStudentName().trim());
        }
        queryWrapper.orderByAsc(Student::getId);

        this.page(page, queryWrapper);

        List<StuVoList> stuVoList = BeanCopyUtils.copyBeanList(page.getRecords(), StuVoList.class);
        PageVo pageVo = new PageVo(stuVoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addStudent(StuAddDTO stuAddDTO) {
        // 校验学号唯一
        if (this.lambdaQuery().eq(Student::getStudentNumber, stuAddDTO.getStudentNumber()).exists()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST);
        }

        Student student = new Student();
        student.setStudentNumber(stuAddDTO.getStudentNumber());
        student.setStudentName(stuAddDTO.getStudentName());
        student.setAccount(stuAddDTO.getAccount());
        // 使用 Md5Util 加密密码
        String passwordHash = Md5Util.getMD5String(stuAddDTO.getPassword());
        student.setPasswordHash(passwordHash);
        student.setEmail(stuAddDTO.getEmail());
        student.setPhone(stuAddDTO.getPhone());
        student.setAddress(stuAddDTO.getAddress());
        student.setGender(stuAddDTO.getGender());
        student.setCollege(stuAddDTO.getCollege());
        student.setMajor(stuAddDTO.getMajor());
        student.setClassName(stuAddDTO.getClassName());
        student.setEducationLevel(stuAddDTO.getEducationLevel());
        student.setStatus(1); // 启用状态
        student.setEnrollmentDate(new Date());
        student.setCreateTime(new Date());
        student.setUpdateTime(new Date());
        student.setRole("student");

        boolean saved = this.save(student);
        if (saved) {
            return ResponseResult.okResult("新增学生成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult updateStudent(StuUpdateDTO stuUpdateDTO) {
        Student existing = this.getById(stuUpdateDTO.getId());
        if (existing == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        // 检查学号是否被其他人占用
        if (StringUtils.hasText(stuUpdateDTO.getStudentNumber())) {
            boolean exists = this.lambdaQuery()
                    .ne(Student::getId, stuUpdateDTO.getId())
                    .eq(Student::getStudentNumber, stuUpdateDTO.getStudentNumber())
                    .exists();
            if (exists) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_EXIST);
            }
            existing.setStudentNumber(stuUpdateDTO.getStudentNumber());
        }

        existing.setStudentName(stuUpdateDTO.getStudentName());
        existing.setAccount(stuUpdateDTO.getAccount());
        existing.setEmail(stuUpdateDTO.getEmail());
        existing.setPhone(stuUpdateDTO.getPhone());
        existing.setAddress(stuUpdateDTO.getAddress());
        existing.setGender(stuUpdateDTO.getGender());
        existing.setCollege(stuUpdateDTO.getCollege());
        existing.setMajor(stuUpdateDTO.getMajor());
        existing.setClassName(stuUpdateDTO.getClassName());
        existing.setEducationLevel(stuUpdateDTO.getEducationLevel());
        existing.setUpdateTime(new Date());
        existing.setStatus(stuUpdateDTO.getStatus());
        boolean updated = this.updateById(existing);
        if (updated) {
            return ResponseResult.okResult("更新学生信息成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    @Override
    public ResponseResult deleteStudents(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }

        boolean removed = this.removeByIds(ids);
        if (removed) {
            return ResponseResult.okResult("删除成功");
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    public ResponseResult register(String username, String account, String password) {
        // 判断是否存在这个用户
        LambdaQueryWrapper<Student> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Student::getStudentName, username);
        Student u = stuMapper.selectOne(queryWrapper);
        // 用户存在
        if (!Objects.isNull(u)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.USERNAME_EXIST);
        }
        // 用户不存在，进行注册
        Student user = new Student();
        user.setStudentName(username);
        user.setAccount(account);
        // 加入对 student_number 的设定，这里假设有一个方法 generateStudentNumber 用于生成唯一的学号
        user.setStudentNumber("1011");
        // 加密密码
        String md5String = Md5Util.getMD5String(password);
        user.setPasswordHash(md5String);
        stuMapper.insert(user);
        return ResponseResult.okResult();
    }
}