# 第四章 图表 Mermaid 源码

> 使用方法：复制到 [mermaid.live](https://mermaid.live) 在线渲染，或支持 Mermaid 的编辑器中查看。

---

## 图4.1 系统总体架构图

```mermaid
graph TB
    subgraph 展示层
        A1[Vue.js 3 前端框架]
        A2[Element Plus UI组件库]
        A3[ECharts 数据可视化]
        A4[Axios HTTP客户端]
        A5[WebSocket实时通信]
    end

    subgraph 业务层
        B1[Spring Boot 3.2 框架]
        B2[RESTful API 服务]
        B3[WebSocket 推送服务]
        B4[JWT 身份认证]
        B5[异常检测引擎]
    end

    subgraph 算法层
        C1[孤立森林<br/>Isolation Forest]
        C2[阈值规则引擎<br/>Rule Engine]
        C3[Z-Score<br/>统计方法]
    end

    subgraph 数据层
        D1[MySQL 8.0 数据库]
        D2[MyBatis-Plus ORM]
        D3[8张核心业务表]
    end

    A1 --> A2
    A1 --> A3
    A1 --> A4
    A1 --> A5

    B1 --> B2
    B1 --> B3
    B1 --> B4
    B1 --> B5

    B5 --> C1
    B5 --> C2
    B5 --> C3

    B2 --> D2
    D2 --> D1
    D2 --> D3

    A4 -. HTTP请求 .-> B2
    A5 -. WebSocket .-> B3
```

---

## 图4.2 系统技术架构图

```mermaid
graph LR
    subgraph 前端
        F1[Vue.js 3]
        F2[Element Plus]
        F3[ECharts]
        F4[Vue Router]
        F5[Axios]
        F6[Pinia 状态管理]
    end

    subgraph 后端
        S1[Spring Boot 3.2]
        S2[Spring WebSocket]
        S3[Spring Security + JWT]
        S4[MyBatis-Plus]
        S5[算法模块]
    end

    subgraph 数据库
        M1[MySQL 8.0]
        M2[user表]
        M3[coal_mine表]
        M4[monitoring_data表]
        M5[accident表]
        M6[evaluation_train/test表]
    end

    F1 --> F2
    F1 --> F3
    F1 --> F4
    F1 --> F5
    F1 --> F6

    S1 --> S2
    S1 --> S3
    S1 --> S4
    S1 --> S5

    S4 --> M1
    M1 --> M2
    M1 --> M3
    M1 --> M4
    M1 --> M5
    M1 --> M6

    F5 -. REST API .-> S1
    F5 -. WebSocket .-> S2
```

---

## 图4.3 系统数据库E-R图

```mermaid
erDiagram
    USER {
        BIGINT id PK
        VARCHAR username
        VARCHAR password
        VARCHAR role
    }

    COAL_MINE {
        BIGINT id PK
        VARCHAR name
        VARCHAR location
        BIGINT capacity
    }

    MONITORING_DATA {
        BIGINT id PK
        BIGINT coal_mine_id FK
        DOUBLE gas_concentration
        DOUBLE temperature
        DATETIME monitoring_date
    }

    ACCIDENT {
        BIGINT id PK
        BIGINT coal_mine_id FK
        VARCHAR accident_type
        INT severity_level
    }

    SAFETY_INSPECTION {
        BIGINT id PK
        BIGINT coal_mine_id FK
        DATE inspection_date
        VARCHAR result
    }

    PERSONNEL {
        BIGINT id PK
        BIGINT coal_mine_id FK
        VARCHAR name
        VARCHAR position
    }

    EVAL_TRAIN {
        BIGINT id PK
        BIGINT coal_mine_id FK
        DOUBLE gas_concentration
        DOUBLE temperature
    }

    EVAL_TEST {
        BIGINT id PK
        BIGINT coal_mine_id FK
        TINYINT is_anomaly
        VARCHAR anomaly_type
    }

    COAL_MINE ||--o{ MONITORING_DATA : has
    COAL_MINE ||--o{ ACCIDENT : has
    COAL_MINE ||--o{ SAFETY_INSPECTION : has
    COAL_MINE ||--o{ PERSONNEL : employs
    EVAL_TRAIN }o--|| COAL_MINE : references
    EVAL_TEST }o--|| COAL_MINE : references
```

---

## 图4.4 孤立树构建过程示意图

```mermaid
graph TD
    ROOT["根节点<br/>256个样本<br/>选择特征: 瓦斯浓度<br/>分割值: 0.5%"]

    LEFT1["节点A<br/>128个样本<br/>瓦斯 < 0.5%<br/>选择特征: CO浓度<br/>分割值: 24ppm"]
    RIGHT1["节点B<br/>128个样本<br/>瓦斯 >= 0.5%<br/>选择特征: 温度<br/>分割值: 35°C"]

    LEFT2["节点C<br/>64个样本<br/>CO < 24ppm<br/>选择特征: 通风率<br/>分割值: 0.6"]
    RIGHT2["节点D<br/>64个样本<br/>CO >= 24ppm<br/>...继续分割"]

    LEFT3["节点E<br/>32个样本<br/>通风率 < 0.6<br/>路径长度: 5"]
    RIGHT3["节点F<br/>32个样本<br/>通风率 >= 0.6<br/>...继续"]

    LEAF1["叶子L1<br/>8个样本<br/>路径长度=5"]
    LEAF2["叶子L2<br/>12个样本<br/>路径长度=5"]

    ROOT -->|瓦斯<0.5%| LEFT1
    ROOT -->|瓦斯>=0.5%| RIGHT1

    LEFT1 -->|CO<24ppm| LEFT2
    LEFT1 -->|CO>=24ppm| RIGHT2

    LEFT2 -->|通风率<0.6| LEFT3
    LEFT2 -->|通风率>=0.6| RIGHT3

    LEFT3 --> LEAF1
    LEFT3 --> LEAF2

    style ROOT fill:#FF6B6B,color:#fff
    style LEAF1 fill:#4CAF50,color:#fff
    style LEAF2 fill:#4CAF50,color:#fff
```

---

## 图4.5 模型隔离设计示意图

```mermaid
graph TB
    subgraph 左侧_实时监测系统
        direction TB
        A1[Spring 容器]
        A2["@Bean<br/>IsolationForestAnomalyDetector<br/>单例实例"]
        A3[WebSocket 实时数据流<br/>每3秒推送]
        A4[analyze 方法<br/>异常检测 + 风险等级]
        A5[前端大屏实时展示]

        A1 --> A2
        A3 --> A4
        A4 --> A5
        A2 -. 使用 .-> A4
    end

    subgraph 右侧_评估系统
        direction TB
        B1[用户操作: 上传CSV]
        B2["new IsolationForestAnomalyDetector<br/>独立实例 非Spring管理"]
        B3[evaluation_train 表<br/>训练数据 正常工况]
        B4[训练: buildForest<br/>100棵孤立树]
        B5[evaluation_test 表<br/>测试数据 含标签]
        B6[三方法对比<br/>IF / 规则 / Z-Score]
        B7[评估报告<br/>F1/精确率/召回率]

        B1 --> B2
        B3 --> B2
        B2 --> B4
        B5 --> B6
        B4 --> B6
        B6 --> B7
    end

    style A2 fill:#42A5F5,color:#fff
    style B2 fill:#66BB6A,color:#fff

    A2 -. 完全隔离 互不影响 .-> B2
```

---

## 图4.6 算法评估流程图

```mermaid
flowchart TD
    S1([开始])
    S2[步骤1: 上传训练CSV<br/>导入 evaluation_train 表]
    S3[步骤2: 上传测试CSV<br/>导入 evaluation_test 表]
    S4{数据量检查<br/>训练>=50 测试>=10?}
    S5[步骤3a: 创建独立IF实例<br/>加载训练数据 addTrainingSample]
    S6[步骤3b: IF训练<br/>构建100棵孤立树]
    S7[步骤3c: 计算Z-Score基线<br/>19维特征的全局μ和σ]
    S8[步骤4: 遍历测试数据]
    S9[方法1: IF预测<br/>predictAnomalyScore >= 0.45?]
    S10[方法2: 阈值规则<br/>pureRuleScore > 0?]
    S11[方法3: Z-Score<br/>computeGlobalZScore >= 0.33?]
    S12[步骤5: 与is_anomaly<br/>标准答案对比<br/>统计TP/FP/TN/FN]
    S13[步骤6: 计算指标<br/>Precision/Recall/F1/Accuracy]
    S14[输出对比报告<br/>最佳方法 + 分离度分析]
    S15([结束])

    S1 --> S2
    S2 --> S3
    S3 --> S4
    S4 -->|满足| S5
    S4 -->|不满足| S15
    S5 --> S6
    S5 --> S7
    S6 --> S8
    S7 --> S8
    S8 --> S9
    S8 --> S10
    S8 --> S11
    S9 --> S12
    S10 --> S12
    S11 --> S12
    S12 --> S13
    S13 --> S14
    S14 --> S15
```

---

## 图4.7 实时监测数据流图

```mermaid
flowchart LR
    A[定时任务<br/>MonitoringDataSimulator<br/>每3秒触发]
    --> B[遍历6个煤矿]
    --> C[生成监测数据<br/>19维传感器读数]
    --> D{孤立森林分析<br/>analyze方法}
    --> E[综合分数计算<br/>0.7×IF + 0.3×规则]
    --> F[风险等级判定<br/>1-5级 绿蓝黄橙红]
    --> G{风险>=3级?<br/>黄色及以上}
    -->|是| H[记录预警日志]
    --> I[WebSocket推送<br/>推送给订阅前端]
    --> J[前端大屏更新<br/>ECharts图表刷新]
    
    G -->|否| I

    D -. 调用 .-> IF[IsolationForestAnomalyDetector<br/>Spring Bean]
    IF -. 使用训练好的 .-> FOREST[100棵孤立树]

    style A fill:#42A5F5,color:#fff
    style D fill:#FF9800,color:#fff
    style F fill:#F44336,color:#fff
    style J fill:#4CAF50,color:#fff
```

---

## 图4.8 算法评估页面设计（UI线框图）

由于 Mermaid 不擅长做UI线框图，这里用 HTML 方式呈现页面结构：

```
┌─────────────────────────────────────────────────────────┐
│  算法对比评估                                             │
│  上传真实数据 → 独立训练模型 → 多方法对比                 │
├─────────────────────────────────────────────────────────┤
│  ┌─ 步骤1：上传训练数据（正常工况CSV） ─────────────┐   │
│  │  [选择训练CSV] 已选: train_normal.csv             │   │
│  │  [上传 ✓]                                        │   │
│  │  已上传 4375 条训练数据                           │   │
│  └───────────────────────────────────────────────────┘   │
│  ┌─ 步骤2：上传测试数据（含标签CSV） ───────────────┐   │
│  │  [选择测试CSV] 已选: test_labeled.csv             │   │
│  │  [上传 ✓]                                        │   │
│  │  已上传 3285 条（正常 3193 + 异常 92）            │   │
│  └───────────────────────────────────────────────────┘   │
│  ┌─ 步骤3：运行评估 ────────────────────────────────┐   │
│  │  [运行评估 ★]  [清空数据]                         │   │
│  └───────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────┐   │
│  │  ✓ 最佳方法：孤立森林 IF                           │   │
│  │  综合F1分数最高(71.6%)，且召回率远超其他方法       │   │
│  └──────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────┐   │
│  │  方法对比表                                       │   │
│  │  ┌─────────┬──────┬──────┬──────┬──────┬────────┐│   │
│  │  │ 方法     │ F1   │精确率│召回率│准确率│TP/FP/FN││   │
│  │  ├─────────┼──────┼──────┼──────┼──────┼────────┤│   │
│  │  │孤立森林  │71.6% │90.2% │59.3% │98.0% │83/9/57 ││   │
│  │  │阈值规则  │65.1% │95.8% │48.6% │97.5% │...     ││   │
│  │  │Z-Score   │58.3% │88.1% │42.1% │96.8% │...     ││   │
│  │  └─────────┴──────┴──────┴──────┴──────┴────────┘│   │
│  └──────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────┐   │
│  │  分离度对比表                                     │   │
│  │  ┌─────────┬────────┬────────┬────────┐          │   │
│  │  │ 方法     │正常均分│异常均分│分离度  │          │   │
│  │  ├─────────┼────────┼────────┼────────┤          │   │
│  │  │孤立森林  │0.4320  │0.4550  │  2.3   │          │   │
│  │  │阈值规则  │0.1200  │0.6710  │  5.1   │          │   │
│  │  │Z-Score   │0.2850  │0.4650  │  1.8   │          │   │
│  │  └─────────┴────────┴────────┴────────┘          │   │
│  └──────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────┘
```

---

## 图4.9 WebSocket实时通信时序图

```mermaid
sequenceDiagram
    autonumber
    participant F as 前端浏览器
    participant W as WebSocket服务
    participant S as Spring后端
    participant I as 孤立森林检测器
    participant T as 定时任务(3s)

    F->>S: 1. 打开实时监测页面
    F->>W: 2. 建立WebSocket连接<br/>ws://localhost:8080/ws/monitoring/{userId}
    W-->>F: 3. 连接成功
    F->>W: 4. 发送订阅消息<br/>{type:'subscribe', coalMineIds:[1,2,3,4,5,6]}
    W->>S: 5. 记录订阅关系

    loop 每3秒
        T->>S: 6. 触发数据采集
        S->>S: 7. 遍历6个煤矿生成监测数据
        S->>I: 8. 调用analyze方法
        I-->>S: 9. 返回异常分数和风险等级
        S->>W: 10. 推送监测数据+风险等级
        W-->>F: 11. 前端接收数据
        F->>F: 12. 更新大屏显示<br/>ECharts刷新、颜色变化
    end

    Note over S,F: 风险等级>=3级时<br/>额外记录预警日志
```

---

## 图4.10 CSV数据导入流程

```mermaid
flowchart TD
    A([用户选择CSV文件]) --> B[前端验证文件格式<br/>.csv 扩展名]
    B --> C{格式正确?}
    C -->|否| Z[提示错误: 请选择CSV文件]
    Z --> A
    C -->|是| D[FormData封装文件]
    D --> E[POST /api/evaluation/upload-train<br/>或 /api/evaluation/upload-test]
    E --> F[后端 EvalDataService<br/>接收文件]
    F --> G[解析CSV文件<br/>逐行读取]
    G --> H{读取event_label列}
    H -->|normal| I[is_anomaly=0<br/>anomaly_type=正常]
    H -->|gas_buildup等| J[is_anomaly=1<br/>anomaly_type=对应类型]
    H -->|fire_buildup等| J
    H -->|vent_buildup等| J
    H -->|multi_drift| J
    I --> K[填充缺失字段默认值<br/>CO2/H2S/锚杆应力等]
    J --> K
    K --> L[批量插入目标表<br/>evaluation_train 或 evaluation_test]
    L --> M[返回导入条数]
    M --> N([导入完成])

    style A fill:#42A5F5,color:#fff
    style E fill:#FF9800,color:#fff
    style L fill:#4CAF50,color:#fff
    style N fill:#4CAF50,color:#fff
```

---

> 使用说明：
> 1. 打开 https://mermaid.live
> 2. 将对应图的 mermaid 代码粘贴到左侧编辑器
> 3. 右侧实时预览渲染后的图片
> 4. 可导出为 PNG/SVG 插入论文
