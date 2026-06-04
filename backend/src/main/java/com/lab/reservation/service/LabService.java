package com.lab.reservation.service;

import com.lab.reservation.entity.Lab;
import com.lab.reservation.mapper.LabMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LabService {

    @Autowired
    private LabMapper labMapper;

    public List<Lab> findAll() {
        return labMapper.findAll();
    }

    public Lab findById(Long id) {
        return labMapper.findById(id);
    }

    public void addLab(Lab lab) {
        if (lab.getStatus() == null) {
            lab.setStatus(1);
        }
        labMapper.insert(lab);
    }

    public void updateLab(Lab lab) {
        labMapper.update(lab);
    }

    public void deleteLab(Long id) {
        labMapper.deleteById(id);
    }
}
