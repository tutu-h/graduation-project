/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80041 (8.0.41)
 Source Host           : localhost:3306
 Source Schema         : coalaccident

 Target Server Type    : MySQL
 Target Server Version : 80041 (8.0.41)
 File Encoding         : 65001

 Date: 13/05/2026 13:32:50
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for accident
-- ----------------------------
DROP TABLE IF EXISTS `accident`;
CREATE TABLE `accident`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accident_date` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '事故日期',
  `accident_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '事故类型',
  `severity` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '严重程度: 轻微/中度/严重/特别严重',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '事故描述',
  `casualties` int NULL DEFAULT 0 COMMENT '死亡人数',
  `injuries` int NULL DEFAULT 0 COMMENT '受伤人数',
  `economic_loss` double NULL DEFAULT 0 COMMENT '经济损失(万元)',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '未处理' COMMENT '状态: 未处理/处理中/已处理',
  `coal_mine_id` bigint NULL DEFAULT NULL COMMENT '所属煤矿ID',
  `handler` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处理人',
  `handle_date` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '处理日期',
  `handle_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '处理结果',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `coal_mine_id`(`coal_mine_id` ASC) USING BTREE,
  CONSTRAINT `accident_ibfk_1` FOREIGN KEY (`coal_mine_id`) REFERENCES `coal_mine` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '事故信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for coal_mine
-- ----------------------------
DROP TABLE IF EXISTS `coal_mine`;
CREATE TABLE `coal_mine`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '煤矿名称',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '位置',
  `capacity` int NULL DEFAULT NULL COMMENT '产能(吨/年)',
  `established_date` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '成立日期',
  `contact_person` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '正常' COMMENT '状态: 正常/停产/整改中',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '煤矿简介',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '煤矿信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for evaluation_test
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_test`;
CREATE TABLE `evaluation_test`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coal_mine_id` bigint NULL DEFAULT NULL,
  `gas_concentration` double NULL DEFAULT NULL,
  `co_concentration` double NULL DEFAULT NULL,
  `oxygen_concentration` double NULL DEFAULT NULL,
  `co2_concentration` double NULL DEFAULT NULL,
  `h2s_concentration` double NULL DEFAULT NULL,
  `temperature` double NULL DEFAULT NULL,
  `humidity` double NULL DEFAULT NULL,
  `pressure` double NULL DEFAULT NULL,
  `ventilation_rate` double NULL DEFAULT NULL,
  `wind_speed` double NULL DEFAULT NULL,
  `wind_pressure` double NULL DEFAULT NULL,
  `fan_status` tinyint NULL DEFAULT NULL,
  `smoke_concentration` double NULL DEFAULT NULL,
  `roof_displacement` double NULL DEFAULT NULL,
  `anchor_stress` double NULL DEFAULT NULL,
  `microseismic_count` int NULL DEFAULT NULL,
  `water_inflow` double NULL DEFAULT NULL,
  `water_level` double NULL DEFAULT NULL,
  `shearer_current` double NULL DEFAULT NULL,
  `shearer_temperature` double NULL DEFAULT NULL,
  `conveyor_status` tinyint NULL DEFAULT NULL,
  `winch_speed` double NULL DEFAULT NULL,
  `voltage` double NULL DEFAULT NULL,
  `electric_current` double NULL DEFAULT NULL,
  `dust_concentration` double NULL DEFAULT NULL,
  `is_anomaly` tinyint NULL DEFAULT 0 COMMENT '标准答案:0正常,1异常',
  `anomaly_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '异常类型',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3286 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评估测试数据集（含标准答案标签）' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for evaluation_train
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_train`;
CREATE TABLE `evaluation_train`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `coal_mine_id` bigint NULL DEFAULT NULL,
  `gas_concentration` double NULL DEFAULT NULL,
  `co_concentration` double NULL DEFAULT NULL,
  `oxygen_concentration` double NULL DEFAULT NULL,
  `co2_concentration` double NULL DEFAULT NULL,
  `h2s_concentration` double NULL DEFAULT NULL,
  `temperature` double NULL DEFAULT NULL,
  `humidity` double NULL DEFAULT NULL,
  `pressure` double NULL DEFAULT NULL,
  `ventilation_rate` double NULL DEFAULT NULL,
  `wind_speed` double NULL DEFAULT NULL,
  `wind_pressure` double NULL DEFAULT NULL,
  `fan_status` tinyint NULL DEFAULT NULL,
  `smoke_concentration` double NULL DEFAULT NULL,
  `roof_displacement` double NULL DEFAULT NULL,
  `anchor_stress` double NULL DEFAULT NULL,
  `microseismic_count` int NULL DEFAULT NULL,
  `water_inflow` double NULL DEFAULT NULL,
  `water_level` double NULL DEFAULT NULL,
  `shearer_current` double NULL DEFAULT NULL,
  `shearer_temperature` double NULL DEFAULT NULL,
  `conveyor_status` tinyint NULL DEFAULT NULL,
  `winch_speed` double NULL DEFAULT NULL,
  `voltage` double NULL DEFAULT NULL,
  `electric_current` double NULL DEFAULT NULL,
  `dust_concentration` double NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4376 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '评估训练数据集' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for monitoring_data
-- ----------------------------
DROP TABLE IF EXISTS `monitoring_data`;
CREATE TABLE `monitoring_data`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `monitoring_date` datetime NOT NULL COMMENT '监测日期时间',
  `gas_concentration` double NULL DEFAULT NULL COMMENT '瓦斯浓度(%)',
  `co_concentration` double NULL DEFAULT NULL COMMENT '一氧化碳浓度(ppm)',
  `oxygen_concentration` double NULL DEFAULT NULL COMMENT '氧气浓度(%)',
  `co2_concentration` double NULL DEFAULT NULL COMMENT '二氧化碳浓度(%)',
  `h2s_concentration` double NULL DEFAULT NULL COMMENT '硫化氢浓度(ppm)',
  `temperature` double NULL DEFAULT NULL COMMENT '温度(°C)',
  `humidity` double NULL DEFAULT NULL COMMENT '湿度(%)',
  `pressure` double NULL DEFAULT NULL COMMENT '压力(MPa)',
  `ventilation_rate` double NULL DEFAULT NULL COMMENT '通风率',
  `wind_speed` double NULL DEFAULT NULL COMMENT '风速(m/s)',
  `wind_pressure` double NULL DEFAULT NULL COMMENT '风压(Pa)',
  `fan_status` tinyint NULL DEFAULT NULL COMMENT '风机状态：0-停止，1-运行，2-故障',
  `smoke_concentration` double NULL DEFAULT NULL COMMENT '烟雾浓度(%)',
  `roof_displacement` double NULL DEFAULT NULL COMMENT '顶板离层值(mm)',
  `anchor_stress` double NULL DEFAULT NULL COMMENT '锚杆应力(MPa)',
  `microseismic_count` int NULL DEFAULT NULL COMMENT '微震事件数',
  `water_inflow` double NULL DEFAULT NULL COMMENT '涌水量(m³/h)',
  `water_level` double NULL DEFAULT NULL COMMENT '水仓水位(m)',
  `shearer_current` double NULL DEFAULT NULL COMMENT '采煤机电流(A)',
  `shearer_temperature` double NULL DEFAULT NULL COMMENT '采煤机温度(°C)',
  `conveyor_status` tinyint NULL DEFAULT NULL COMMENT '输送带状态：0-正常，1-跑偏，2-打滑',
  `winch_speed` double NULL DEFAULT NULL COMMENT '提升机速度(m/s)',
  `voltage` double NULL DEFAULT NULL COMMENT '电压(V)',
  `electric_current` double NULL DEFAULT NULL COMMENT '电流(A)',
  `dust_concentration` double NULL DEFAULT NULL COMMENT '粉尘浓度',
  `is_normal` tinyint NULL DEFAULT 1 COMMENT '是否正常：0-异常，1-正常',
  `notes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `warning_level` tinyint NULL DEFAULT NULL COMMENT '预警等级：1-绿色, 2-蓝色, 3-黄色, 4-橙色, 5-红色',
  `anomaly_score` double NULL DEFAULT NULL COMMENT '异常分数(0-1)',
  `warning_desc` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '预警描述',
  `coal_mine_id` bigint NULL DEFAULT NULL COMMENT '所属煤矿ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_coal_mine_id`(`coal_mine_id` ASC) USING BTREE,
  INDEX `idx_monitoring_date`(`monitoring_date` ASC) USING BTREE,
  CONSTRAINT `monitoring_data_ibfk_1` FOREIGN KEY (`coal_mine_id`) REFERENCES `coal_mine` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10093 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '监测数据表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for personnel
-- ----------------------------
DROP TABLE IF EXISTS `personnel`;
CREATE TABLE `personnel`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '身份证号',
  `gender` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '性别',
  `age` int NULL DEFAULT NULL COMMENT '年龄',
  `position` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '职位',
  `department` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '部门',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `hire_date` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '入职日期',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '在职' COMMENT '状态: 在职/离职',
  `coal_mine_id` bigint NULL DEFAULT NULL COMMENT '所属煤矿ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `id_card`(`id_card` ASC) USING BTREE,
  INDEX `coal_mine_id`(`coal_mine_id` ASC) USING BTREE,
  CONSTRAINT `personnel_ibfk_1` FOREIGN KEY (`coal_mine_id`) REFERENCES `coal_mine` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '人员信息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for safety_inspection
-- ----------------------------
DROP TABLE IF EXISTS `safety_inspection`;
CREATE TABLE `safety_inspection`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `inspection_date` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '检查日期',
  `inspector` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '检查人',
  `inspection_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '检查类型',
  `inspection_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '检查内容',
  `result` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '检查结果: 合格/不合格/待整改',
  `hazard_count` int NULL DEFAULT 0 COMMENT '隐患数量',
  `coal_mine_id` bigint NULL DEFAULT NULL COMMENT '所属煤矿ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '已完成' COMMENT '状态: 待检查/已完成',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `coal_mine_id`(`coal_mine_id` ASC) USING BTREE,
  CONSTRAINT `safety_inspection_ibfk_1` FOREIGN KEY (`coal_mine_id`) REFERENCES `coal_mine` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '安全检查记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码(MD5加密)',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'user' COMMENT '角色: admin/user',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
