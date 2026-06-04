package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.Lab;
import com.lab.reservation.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lab")
public class LabController {

    @Autowired
    private LabService labService;

    @GetMapping("/list")
    public Result<List<Lab>> list() {
        return Result.success(labService.findAll());
    }

    @GetMapping("/detail/{id}")
    public Result<Lab> detail(@PathVariable Long id) {
        return Result.success(labService.findById(id));
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Lab lab) {
        labService.addLab(lab);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Lab lab) {
        labService.updateLab(lab);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        labService.deleteLab(id);
        return Result.success();
    }
}
