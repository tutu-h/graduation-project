# 第七章图表 Mermaid 源码

## 图 7.1 实时监测场景下算法运行流程图

```mermaid
flowchart TD
    A["定时任务触发<br/>MonitoringDataSimulator.scheduledPush()<br/>每 3 秒执行一次"]
    B{"选择数据源模式"}
    B1["随机模拟监测数据<br/>generateRandomMonitoringData()"]
    B2["读取数据库监测数据"]
    C["形成一条监测记录<br/>MonitoringData"]
    D["构造算法输入对象"]
    E["提取 19 维特征向量<br/>气体/环境/通风/顶板/设备"]
    F["孤立森林异常评分<br/>predictAnomalyScore()"]
    G["规则引擎检测<br/>applyRuleEngine()"]
    H["综合异常分数<br/>0.7 × IF + 0.3 × 规则"]
    I["风险等级判定<br/>calculateRiskLevel()<br/>输出 1-5 级风险"]
    J["生成预警建议与趋势分析<br/>generateSuggestions() / analyzeTrend()"]
    K["设置 shouldAlert 预警标志<br/>异常分数 > 0.55 或存在规则告警<br/>或风险等级 >= 3"]
    L["封装分析结果<br/>AnomalyResult"]
    M["加入训练样本池<br/>addTrainingSample()"]
    N{"样本数 >= 50 且模型未训练?"}
    O["自动训练孤立森林模型<br/>trainModel()<br/>构建 100 棵孤立树"]
    P["封装推送数据对象<br/>监测数据 + 异常分析结果"]
    Q["WebSocket 推送到订阅客户端<br/>CoalMineWebSocket.sendToUser()"]
    R["前端实时监测页面更新<br/>显示异常分数/风险等级/预警建议"]
    S["等待下一轮实时调度"]

    A --> B
    B -->|模拟模式| B1
    B -->|数据库模式| B2
    B1 --> C
    B2 --> C
    C --> D
    D --> E
    E --> F
    E --> G
    F --> H
    G --> H
    H --> I
    I --> J
    J --> K
    K --> L
    L --> M
    M --> N
    N -->|是| O
    N -->|否| P
    O --> P
    P --> Q
    Q --> R
    R --> S

    classDef source fill:#E8F4FD,stroke:#1E88E5,color:#111;
    classDef algo fill:#FFF3E0,stroke:#FB8C00,color:#111;
    classDef output fill:#E8F5E9,stroke:#43A047,color:#111;
    classDef learn fill:#F3E5F5,stroke:#8E24AA,color:#111;

    class A,B,B1,B2,C,D,E source;
    class F,G,H,I,J,K,L algo;
    class P,Q,R,S output;
    class M,N,O learn;
```

说明：该图突出展示了实时监测场景下孤立森林算法与系统业务流程的融合关系，即“实时数据进入系统后，先完成特征提取与异常检测，再进行风险分级和建议生成，最后通过 WebSocket 推送给前端，同时当前样本继续回流到训练池参与模型更新”。
