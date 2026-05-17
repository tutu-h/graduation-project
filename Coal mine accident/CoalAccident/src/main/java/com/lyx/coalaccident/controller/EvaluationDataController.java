package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.algorithm.AlgorithmEvaluator;
import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.service.impl.EvalDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/evaluation")
public class EvaluationDataController {

    @Autowired private EvalDataService dataService;
    @Autowired private AlgorithmEvaluator evaluator;

    /**
     * 上传训练CSV（仅正常数据，无标签）
     */
    @PostMapping("/upload-train")
    public Result uploadTrain(@RequestParam("file") MultipartFile file,
                              @RequestParam(defaultValue = "1") Long coalMineId) {
        if (file.isEmpty()) return Result.error("请选择文件");
        try {
            int n = dataService.importTrainCsv(file.getInputStream(), coalMineId);
            return Result.success("训练数据导入完成", Map.of("count", n));
        } catch (IOException e) {
            return Result.error("读取失败: " + e.getMessage());
        }
    }

    /**
     * 上传测试CSV（带 is_anomaly 标签的标准答案数据）
     */
    @PostMapping("/upload-test")
    public Result uploadTest(@RequestParam("file") MultipartFile file,
                             @RequestParam(defaultValue = "1") Long coalMineId) {
        if (file.isEmpty()) return Result.error("请选择文件");
        try {
            int n = dataService.importTestCsv(file.getInputStream(), coalMineId);
            return Result.success("测试数据导入完成", Map.of("count", n));
        } catch (IOException e) {
            return Result.error("读取失败: " + e.getMessage());
        }
    }

    /**
     * 清空所有评估数据
     */
    @DeleteMapping("/clear")
    public Result clear() {
        dataService.clearAll();
        return Result.success("已清空");
    }

    /**
     * 查看数据统计
     */
    @GetMapping("/stats")
    public Result stats() {
        return Result.success(Map.of(
            "trainCount", dataService.countTrain(),
            "testCount", dataService.countTest(),
            "testNormal", dataService.countTestNormal(),
            "testAnomaly", dataService.countTestAnomaly()
        ));
    }

    /**
     * 基于数据库真实数据运行评估
     */
    @PostMapping("/run")
    public Result run() {
        if (dataService.countTrain() < 50)
            return Result.error("训练数据不足（≥50条），请先上传训练CSV");
        if (dataService.countTest() < 10)
            return Result.error("测试数据不足（≥10条），请先上传测试CSV");
        try {
            AlgorithmEvaluator.EvaluationReport report = evaluator.runOnDatabase();
            return Result.success("评估完成", report);
        } catch (Exception e) {
            return Result.error("评估失败: " + e.getMessage());
        }
    }
}
