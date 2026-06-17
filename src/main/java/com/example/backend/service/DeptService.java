package com.example.backend.service;

import com.example.backend.entity.ComDept;
import com.example.backend.mapper.DeptMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DeptService {

    private final DeptMapper deptMapper;

    public DeptService(DeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    public List<ComDept> findAll() {
        return deptMapper.findAll();
    }

    public List<ComDept> findTree() {
        List<ComDept> flat = deptMapper.findAll();
        Map<Integer, ComDept> map = flat.stream().collect(Collectors.toMap(ComDept::getDeptno, d -> d));
        List<ComDept> roots = new ArrayList<>();
        for (ComDept dept : flat) {
            if (dept.getParentno() == null || dept.getParentno() == 0) {
                roots.add(dept);
            } else {
                ComDept parent = map.get(dept.getParentno());
                if (parent != null) {
                    if (parent.getChildren() == null) parent.setChildren(new ArrayList<>());
                    parent.getChildren().add(dept);
                }
            }
        }
        return roots;
    }

    public ComDept findByDeptno(Integer deptno) {
        return deptMapper.findByDeptno(deptno);
    }

    public void create(ComDept dept) {
        deptMapper.insert(dept);
    }

    public void update(ComDept dept) {
        deptMapper.update(dept);
    }

    public void delete(Integer deptno) {
        deptMapper.delete(deptno);
    }
}
