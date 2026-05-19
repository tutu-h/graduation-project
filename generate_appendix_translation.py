from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml.ns import qn
from docx.shared import Cm, Pt


OUTPUT_PATH = r"D:\资料\毕设\附录Ⅰ-英文相关项目资料翻译.docx"


EN_TITLE = "Technical Material for an Isolation Forest-Based Coal Mine Accident Early Warning System"
CN_TITLE = "基于孤立森林算法的煤矿事故预警系统相关技术资料"


ENGLISH_SECTIONS = [
    (
        "1. Research Background and Practical Motivation",
        [
            "Coal mine production is a typical safety critical industrial scenario in which a large number of environmental, equipment, and operational factors interact continuously. Gas concentration, temperature, air volume, dust level, fan condition, equipment status, and worker activity all change over time, and many of these changes are coupled rather than independent. In conventional supervision practice, operators often rely on threshold alarms configured for a small set of indicators. Such a method is intuitive and easy to deploy, but it has a clear limitation: it is suitable for identifying obvious single variable violations, while it is relatively weak in recognizing the early accumulation of multiple weak abnormal signals. In real production environments, accidents are rarely triggered by only one isolated factor. More often, risk rises gradually as several indicators deviate from their normal patterns at the same time.",
            "For this reason, a coal mine early warning system should not only present raw monitoring values, but also support deeper analysis of abnormal behavior hidden in multivariate data. The practical goal of the present project is to combine business oriented monitoring functions with anomaly detection capability so that the system can discover unusual operating states before an accident develops into a serious event. This idea is particularly meaningful in the context of modern smart mining, where sensor density and data collection frequency are much higher than before. The abundance of data creates an opportunity for algorithm driven supervision, but it also increases the burden on manual inspection. A reliable early warning system therefore needs both an understandable software interface and an effective analytical mechanism.",
            "The project discussed in this appendix is centered on the Isolation Forest algorithm. The reason for choosing this method is not only its sound statistical intuition, but also its suitability for engineering deployment. Compared with some heavily parameterized models, Isolation Forest does not require a strict assumption about data distribution, and it can identify abnormal samples by isolating them through random partitioning. This property makes the method more adaptable to complex industrial monitoring data, where distributions are often skewed, noisy, or partially overlapping. In addition, the model can be trained efficiently on medium scale datasets and can provide anomaly scores that are easy to integrate into a warning strategy.",
            "From an application perspective, the project aims to solve three connected problems. First, it needs to transform heterogeneous monitoring records into analyzable structured data. Second, it needs to use the anomaly detection model to distinguish relatively normal operating states from suspicious ones under real mine data. Third, it needs to feed the analytical results back into the software system in a way that can support timely intervention by users. Therefore, the value of the project is not limited to algorithm experimentation. More importantly, it shows how an algorithm can be embedded into a complete monitoring, analysis, and warning workflow for a real engineering scenario.",
        ],
    ),
    (
        "2. Overall Architecture of the Warning System",
        [
            "The system is designed as an integrated platform containing data management, real time monitoring, algorithm analysis, comparative evaluation, and warning presentation modules. Although each module has its own interface and function set, the design principle is end to end consistency. Data imported by the user should be available for subsequent cleaning, model analysis, and warning display without repeated conversion steps. In other words, the platform is not a collection of isolated pages. It is organized as a coherent application in which data flow and business flow are connected.",
            "At the front end, the platform provides pages for data import, monitoring result browsing, warning message display, and algorithm comparison visualization. These pages are responsible for interacting with users, displaying tables and charts, and presenting the outputs of the back end in a readable form. At the back end, the system carries out file parsing, feature preprocessing, task orchestration, model invocation, and response generation. The back end also undertakes the main responsibility for transforming raw sensor records into analytical results. Because the user’s thesis emphasizes implementation, the core logic is concentrated on the server side where data validation, algorithm execution, and warning rule judgment are performed.",
            "A useful way to understand the architecture is to treat it as a layered process. The first layer is the data access layer, which receives uploaded CSV files and converts them into a structured tabular format. The second layer is the preprocessing and feature organization layer, where missing values, inconsistent types, duplicated records, and extreme measurement noise are handled according to predefined rules. The third layer is the algorithm service layer, which uses Isolation Forest and comparison methods to generate anomaly scores, labels, and evaluation statistics. The fourth layer is the application layer, which maps these outputs into monitoring dashboards, warning levels, and testing reports. This layered architecture helps the system remain readable and maintainable during development.",
            "Another important architectural consideration is the relationship between offline analysis and real time warning. Offline analysis is used to inspect historical data, compare algorithms, and verify whether the model can distinguish abnormal states under real monitoring records. Real time warning, in contrast, focuses on rapid response to newly arriving data. The same analytical backbone should support both scenarios. Therefore, the project reuses the same core anomaly detection logic while differing in input timing and output presentation. This design reduces code duplication and also helps ensure that conclusions from system testing can be linked directly to the warning behavior observed in the monitoring module.",
        ],
    ),
    (
        "3. Monitoring Data, Feature Representation, and Data Quality Control",
        [
            "A warning system can only be as reliable as the data it receives. In coal mine monitoring, raw records usually include multiple sensor variables, timestamps, equipment identifiers, and status related attributes. Such data often arrive from different devices and may contain missing observations, repeated timestamps, measurement drift, or formatting inconsistencies caused by export tools. If these issues are passed directly into the algorithm layer, the model may interpret data quality defects as actual anomalies. Therefore, a significant part of the project is devoted to feature representation and quality control before model training or warning calculation begins.",
            "Feature representation means converting business fields into a form suitable for anomaly detection. For example, continuous indicators such as gas concentration, temperature, humidity, wind speed, or dust level can be used as numerical features after type normalization. Time related fields may be retained for sorting and context analysis, while identifiers and labels can be used for grouping or testing rather than being injected blindly into the model. When multiple monitoring indicators are combined into one sample vector, the model can capture interaction patterns among them. This is important because many unsafe states are not extreme in any single variable but become suspicious when several variables move together in an unusual direction.",
            "Data quality control in the project follows several practical steps. First, the system checks whether the uploaded file has the required columns and whether the basic record structure is intact. Second, it performs type conversion and removes obvious invalid symbols so that numerical fields can be processed consistently. Third, it handles missing values and repeated rows using rules that reduce information loss while preventing direct contamination of model inputs. Fourth, it applies feature scaling or standardized handling where needed, because variables with very different ranges can distort subsequent calculations or visual comparisons. These operations are implemented on the back end so that users can upload data through the interface without manually editing the files each time.",
            "An additional concern is the distinction between real anomalies and noise. In industrial systems, a single abrupt point may be caused by transient communication problems, sensor vibration, or incomplete transmission. If the warning system treats every isolated noisy point as a major risk, users will quickly lose trust in the platform. For that reason, the project combines algorithm output with contextual inspection and warning logic rather than using a raw abnormal label alone as the final conclusion. This approach improves the practical value of the system by keeping the data pipeline strict enough for modeling while still respecting the uncertainty present in real monitoring environments.",
        ],
    ),
    (
        "4. Isolation Forest Modeling Strategy in the Project",
        [
            "The central analytical method of the project is Isolation Forest, an unsupervised anomaly detection algorithm based on the idea that anomalous samples are easier to isolate than normal ones. Instead of estimating dense probability distributions or constructing explicit class boundaries, the method repeatedly partitions the feature space with randomly selected features and split values. A sample that differs significantly from the majority tends to fall into a small region early in the partitioning process, which means its average path length in the isolation trees is shorter. This structural property allows the algorithm to assign anomaly scores without requiring a large number of labeled accident samples.",
            "The modeling strategy in this project is guided by the characteristics of coal mine monitoring data. First, because truly dangerous states are relatively rare and labels may be incomplete, a supervised classifier would be difficult to train reliably. Second, monitoring indicators can exhibit non Gaussian distributions, local fluctuations, and changing baselines across periods. Isolation Forest is suitable here because it focuses on relative isolation behavior rather than on a rigid distributional assumption. Third, the algorithm is computationally efficient enough to support repeated experiments and deployment oriented testing within the project scale.",
            "In implementation terms, the system organizes cleaned multivariate samples into the feature matrix required by the model. The model is then initialized with parameters such as the number of trees, sample size, random seed, and contamination related setting. During fitting, each tree is built from randomly sampled data and random split rules. After training, each monitoring record can be assigned an anomaly score and an outlier label. The project uses these results not only for back end analysis, but also for real time warning presentation. The key point is that the algorithm is not kept as an isolated academic component. Its outputs are injected directly into the system’s monitoring and alarm workflow.",
            "The project also emphasizes interpretability at the application level. Although Isolation Forest is not a rule based model, its practical meaning can still be explained clearly. If a record receives a high anomaly score, this indicates that its feature combination is easier to isolate from the rest of the operating data. In the context of the system, such a result suggests that the current monitoring state differs from the normal production pattern and deserves additional attention. When the model output is combined with threshold based safety rules and user facing status indicators, the final warning message becomes more actionable than a purely numerical score. This combination is one of the main reasons the algorithm can be integrated effectively into the project.",
            "Another strategic point is the use of algorithm comparison. The system does not present Isolation Forest results in a vacuum. Instead, the testing module allows comparison with other methods so that the performance of the chosen model can be discussed using real data. Through this design, the project demonstrates not only that Isolation Forest can run inside the system, but also that it has practical advantages in the given scenario, such as stronger sensitivity to composite anomalies or better balance between detection capability and engineering simplicity. This comparative perspective strengthens the credibility of the modeling decision.",
        ],
    ),
    (
        "5. Warning Decision Logic and Real-Time Analysis Flow",
        [
            "The warning function of the project is built on the idea that anomaly detection results should be transformed into understandable operational decisions. A monitoring platform becomes valuable only when it can help users notice risk, locate abnormal records, and respond in time. Therefore, the real time analysis flow starts from newly received or selected monitoring data, passes through preprocessing and model inference, and finally produces a status judgment that is visible on the interface. This end to end flow ensures that the algorithm is directly connected to system behavior rather than remaining a background experiment.",
            "A typical real time analysis cycle includes several steps. The system first reads the latest batch of monitoring records or the user selected dataset. It then applies the same preprocessing rules used during model preparation so that feature semantics remain consistent. After that, the Isolation Forest model generates anomaly scores and labels for the incoming samples. These outputs are examined together with business conditions, such as whether key safety indicators are near critical ranges or whether abnormal points appear continuously within a short period. Based on this combined judgment, the system assigns a warning level and displays the corresponding result on the monitoring page.",
            "This design is important because a raw anomaly label is often insufficient for operational decision making. For example, if a sample is weakly abnormal but no key safety indicator is close to a dangerous level, the system may record it as a point requiring observation rather than trigger a strong warning immediately. On the other hand, if several consecutive records show high anomaly scores and major indicators rise together, the system should escalate the alert more aggressively. Such logic reflects the practical requirement of balancing sensitivity and stability. A warning system that is too insensitive misses risks, while one that is too nervous creates alarm fatigue.",
            "In software terms, the monitoring module and the warning module are linked through structured outputs returned by the back end. These outputs may include the current sample status, anomaly score, label, statistical summaries, and human readable messages. The front end then renders charts, cards, tables, or highlighted records according to the result. The thesis can therefore present screenshots of the monitoring interface together with key back end code fragments that execute the algorithm and generate warning conclusions. This pairing of interface evidence and implementation logic is exactly what makes the system implementation chapter convincing.",
        ],
    ),
    (
        "6. Comparative Evaluation Under Real Test Data",
        [
            "System testing is a necessary bridge between algorithm design and application credibility. In this project, testing is not limited to whether pages can be opened or files can be uploaded. More importantly, it examines whether the algorithm comparison module can produce meaningful results on real monitoring data and whether those results support the system’s warning objective. The use of real test data is especially important. Synthetic data may help illustrate a principle, but it often fails to reflect the noise structure, indicator coupling, and operating variability found in actual industrial records. Therefore, the project uses real data collected from the relevant monitoring context to evaluate algorithm behavior.",
            "The comparative evaluation focuses on the practical performance of Isolation Forest relative to alternative methods. Evaluation dimensions may include anomaly recognition effect, stability under noisy data, computational efficiency, and the consistency between detected abnormal points and domain expectations. The goal is not to claim that one algorithm is universally best in every scenario. Instead, the project aims to show that within the current coal mine warning task, Isolation Forest provides a reasonable balance between detection sensitivity, implementation complexity, and integration convenience. This conclusion is more persuasive when supported by screenshots of testing pages and by concise descriptions of the testing procedure.",
            "A sound testing process generally includes data preparation, parameter configuration, execution of multiple algorithms, result visualization, and interpretation of output differences. Data preparation verifies that the test dataset is complete and comes from real monitoring records. Parameter configuration keeps the comparison fair by choosing settings that are appropriate rather than artificially favorable. Execution and visualization allow the user to inspect detection outputs through tables, evaluation charts, or highlighted samples. Interpretation then explains why the selected algorithm is suitable for the warning system. In the present project, the comparison module plays a key role because it demonstrates that the algorithmic choice is grounded in experimental observation rather than stated without evidence.",
            "The results of real data testing are valuable for another reason: they help connect Chapter Six and Chapter Seven of the thesis. Chapter Six can present the testing method, screenshots, and comparative conclusions, while Chapter Seven can further analyze how the Isolation Forest mechanism contributes to the system in real operation. This continuity prevents the thesis from separating system implementation and algorithm discussion into unrelated parts. Instead, testing results become shared evidence that supports both the reliability of the software and the validity of the algorithm integration strategy.",
        ],
    ),
    (
        "7. Current Limitations and Directions for Further Improvement",
        [
            "Although the project demonstrates the feasibility of integrating Isolation Forest into a coal mine accident early warning system, it still has several limitations that should be recognized objectively. The first limitation concerns data coverage. Real monitoring data improve authenticity, but they may still reflect only a limited time span, equipment condition, or working environment. If operating patterns change significantly across mines or across long production cycles, the model may need retraining or recalibration. This means that practical deployment should always consider data drift and scenario adaptation rather than assuming that one trained model will remain optimal forever.",
            "The second limitation lies in interpretability and decision support. Isolation Forest can indicate that a sample is anomalous, but it does not directly explain which feature contributed most in a domain specific sense. For professional users, especially in safety management, explanation matters because intervention measures depend on understanding why a warning was issued. The current project partially addresses this issue through combined monitoring displays and rule based contextual judgment, but there is still room to improve explanation by adding feature contribution analysis, local interpretation tools, or trend decomposition views.",
            "The third limitation is that warning effectiveness depends not only on the algorithm, but also on system interaction design and operational workflow. If the interface does not present the warning clearly, or if alerts are not connected to practical handling procedures, good analytical results may still fail to generate timely action. Therefore, future improvement should include better visualization of anomaly trends, clearer differentiation among warning levels, and stronger support for tracing the evolution of abnormal records over time. Such enhancements would make the system more useful for day to day supervision.",
            "In future work, the project could also explore hybrid strategies that combine Isolation Forest with threshold rules, temporal sequence models, or expert knowledge constraints. Another promising direction is online model updating, which would allow the system to adapt gradually as new monitoring data accumulate. In addition, larger scale validation across different mines or different operating conditions would help verify the generalizability of the approach. Even with these limitations, the current project provides a meaningful foundation: it shows that an unsupervised anomaly detection algorithm can be combined with a practical software system to support safer coal mine monitoring and earlier identification of suspicious operational states.",
        ],
    ),
]


CHINESE_SECTIONS = [
    (
        "1. 研究背景与现实动因",
        [
            "煤矿生产属于典型的安全敏感型工业场景，环境参数、设备状态与人员作业等多种因素持续耦合变化。瓦斯浓度、温度、风量、粉尘水平、通风设备运行状态以及相关生产指标并不是彼此独立变化的，而是在时间维度上共同作用。传统监测工作通常依赖少量指标的固定阈值报警，这种方式直观、易部署，但也存在明显局限，即它更适合识别单一指标的显著越界情况，对于多个弱异常信号逐步叠加形成的潜在风险识别能力不足。真实事故往往不是由某一个变量瞬间失控直接引发，而是多项指标同时偏离正常模式，在积累过程中逐渐演化为危险状态。",
            "基于这一现实需求，煤矿事故预警系统不应只承担数据展示功能，还应具备对多维监测数据中隐含异常行为进行分析的能力。本项目的实际目标，就是将业务化监测功能与异常检测能力结合起来，使系统能够在事故形成之前发现可疑运行状态。在智慧矿山建设背景下，传感器布设更加密集，数据采集频率不断提升，海量监测数据为算法参与安全监管提供了条件，但同时也大幅增加了人工巡检与人工研判的负担。因此，一个具有实用价值的预警系统必须同时具备可理解的软件界面与有效的分析机制。",
            "本附录所对应的项目以孤立森林算法为核心分析方法。选择该算法并不仅仅因为其理论结构较为清晰，更因为它具备较好的工程适配性。与部分对数据分布要求较高、参数较复杂的模型相比，孤立森林不依赖严格的分布假设，而是通过随机划分不断“孤立”样本，从而识别异常点。对于煤矿监测这类具有偏态分布、噪声干扰与变量耦合特征的工业数据而言，这种方法更加灵活。此外，该模型训练效率较高，异常评分结果也便于纳入系统预警逻辑之中。",
            "从应用角度看，本项目着重解决三个连续问题：第一，将来源异构的监测记录转化为可分析的结构化数据；第二，基于真实煤矿监测数据，利用异常检测模型区分相对正常状态与可疑风险状态；第三，将分析结果进一步反馈到软件系统中，以支持用户及时干预。由此可见，本项目的意义并不局限于算法实验本身，更重要的是展示如何把算法嵌入真实工程场景下完整的“监测—分析—预警”闭环流程中。",
        ],
    ),
    (
        "2. 预警系统的总体架构",
        [
            "系统被设计为一个集数据管理、实时监测、算法分析、对比评估与预警展示于一体的综合平台。虽然各个模块在界面表现和功能侧重点上有所区别，但其总体设计原则是保持端到端的一致性。用户导入的数据应当能够无缝进入后续的数据清洗、模型分析和预警展示流程，而不需要在不同模块之间反复转换格式。也就是说，该平台并不是若干孤立页面的简单拼接，而是一个围绕数据流与业务流组织起来的完整应用系统。",
            "在前端层面，平台提供数据导入、监测结果浏览、预警信息显示以及算法对比可视化等页面，负责完成与用户的交互、表格与图表展示以及后端结果的可视化呈现。在后端层面，系统承担文件解析、特征预处理、任务调度、模型调用和结果封装等核心职责。尤其在论文第五章“编码实现”部分，真正体现技术实现深度的内容主要集中在服务端，因为数据校验、算法执行和预警判定等关键逻辑均在后端完成。",
            "若从结构层次来理解该系统，可以将其划分为四个环节。第一层是数据接入层，用于接收用户上传的 CSV 文件并完成结构化解析；第二层是预处理与特征组织层，主要处理缺失值、类型不一致、重复记录以及异常噪声等问题；第三层是算法服务层，负责调用孤立森林及对比算法，生成异常评分、异常标签与评估统计结果；第四层则是应用呈现层，将上述结果映射为监测看板、预警等级和测试报告。这样的分层设计有利于代码可读性和后续维护，也有助于论文撰写时清晰说明系统内部逻辑。",
            "系统架构中另一个重要考虑是离线分析与实时预警之间的关系。离线分析主要面向历史数据检验、算法对比和模型有效性验证，而实时预警则面向新到达监测数据的快速响应。二者虽然业务场景不同，但应当共享同一套核心分析逻辑。因此，本项目在输入时序和结果呈现方式上做出区分，同时尽量复用相同的异常检测基础能力，以减少重复开发，并使系统测试结论能够直接对应到实时监测模块中的预警行为。",
        ],
    ),
    (
        "3. 监测数据、特征表达与数据质量控制",
        [
            "一个预警系统的可信度，很大程度上取决于它接收和处理数据的质量。在煤矿监测场景下，原始记录通常包含多种传感器指标、时间戳、设备编号以及状态相关属性。这些数据往往来自不同设备或不同导出环节，因此可能存在缺失值、重复时间、测量漂移以及格式不统一等问题。如果不经过处理便直接送入算法层，模型很可能把数据质量缺陷误识别为风险异常。因此，本项目在建模和预警之前，专门对特征表达和数据质量控制进行了较为严格的设计。",
            "特征表达的核心是把业务字段转化为适合异常检测的数值表示形式。例如，瓦斯浓度、温度、湿度、风速、粉尘浓度等连续型指标，在完成类型归一化后可以作为数值特征直接进入模型；时间字段可以用于排序与上下文分析，而标识字段和标签字段则更多用于分组管理或测试验证，而不是简单地无差别输入模型。通过将多项监测指标组合成一个样本向量，模型才能识别变量之间的联动关系。这一点非常关键，因为许多危险状态并不是单变量极端异常，而是多个变量同时以非正常方式变化后才表现出明显风险。",
            "本项目中的数据质量控制主要包括若干实际步骤。首先，系统会检查上传文件是否包含必要字段，并验证记录结构是否完整；其次，对数值字段进行类型转换并清理明显无效符号，保证后续处理的一致性；再次，对缺失值和重复行进行规则化处理，在尽量保留有效信息的同时避免污染模型输入；最后，根据需要对不同量纲特征进行标准化或缩放处理，避免数值范围差异过大影响后续分析和可视化展示。这些操作由后端统一完成，用户无须每次在上传前手工清洗数据，从而提升了系统的易用性。",
            "此外，还需要区分“真实异常”和“噪声扰动”。在工业监测环境中，某个突变点可能来源于瞬时通信故障、传感器抖动或采集不完整，而不一定意味着真实风险。如果系统把每一个孤立噪声点都判定为严重告警，用户很快就会失去对平台的信任。因此，本项目并没有直接把模型输出的原始异常标签等同于最终结论，而是将其与上下文信息和预警规则共同使用。这种做法使数据处理链路既能满足建模要求，又能更好适应真实监测环境中的不确定性。",
        ],
    ),
    (
        "4. 项目中的孤立森林建模策略",
        [
            "本项目的核心分析方法是孤立森林算法。该算法属于无监督异常检测方法，其基本思想在于：异常样本由于与大多数正常样本差异较大，因此在随机划分过程中更容易被较早“孤立”出来。与需要估计复杂概率分布或构造明确类别边界的方法不同，孤立森林通过随机选择特征和划分点，不断切分特征空间。若某个样本与总体差异明显，它往往会在较少划分步骤内落入独立区域，也就是说在孤立树中的平均路径长度更短。借助这一特性，算法无需大量已标注事故样本，也能对记录给出异常评分。",
            "本项目之所以采用这种建模策略，主要是由煤矿监测数据的特点决定的。首先，真正危险状态在数据中通常占比较低，且异常标签可能并不完整，因此直接训练监督分类模型存在困难。其次，监测指标往往呈现非高斯分布、局部波动明显，且在不同时间段可能存在基线变化。孤立森林更加关注样本之间的相对“可孤立性”，而不是要求数据满足固定分布假设，因此更适合这类工业场景。再者，该算法计算效率较高，适合在项目开发和部署验证阶段进行多次实验与快速调用。",
            "在实现层面，系统会先将完成清洗与整理的多维监测样本组织成模型所需的特征矩阵，再根据树数量、采样规模、随机种子以及污染比例等参数初始化模型。训练过程中，每棵孤立树都通过随机抽样与随机划分规则构建完成；训练结束后，系统可以为每条监测记录生成异常评分和异常标签。本项目并未把这些输出停留在后端分析层面，而是进一步将其接入实时监测与预警流程，使算法结果能够直接作用于系统行为。这一点正是论文第七章需要重点体现的“算法与系统融合”内容。",
            "项目还强调算法结果在应用层面的可解释表达。虽然孤立森林不是规则型模型，但其结论并非不可说明。若某条记录获得较高异常评分，说明该记录的特征组合相较于其他运行样本更容易被快速分离；在系统语境下，这意味着当前监测状态偏离正常生产模式，需要被重点关注。再将该结果与关键安全指标阈值、连续异常出现情况以及用户可见状态提示相结合，最终生成的预警信息就比单纯的数值输出更具有可操作性。这也是孤立森林能够真正嵌入本项目中的重要原因。",
            "此外，项目还通过算法对比来增强建模选择的可信度。系统并不是孤立地展示孤立森林的结果，而是通过测试模块与其他方法进行比较，从真实数据角度分析其表现差异。这样的设计能够说明：孤立森林不仅可以在系统中运行，而且在当前煤矿预警任务中具备一定实践优势，例如对复合型异常更敏感，或在检测效果与工程复杂度之间取得较好的平衡。这种“对比后选择”的思路，比单纯陈述模型名称更具说服力。",
        ],
    ),
    (
        "5. 预警判定逻辑与实时分析流程",
        [
            "本项目的预警功能建立在一个核心理念之上，即异常检测结果必须转化为用户能够理解和使用的业务判断。一个监测平台只有在能够帮助用户及时发现风险、定位异常记录并支持快速响应时，才真正具有应用价值。因此，实时分析流程从新接收或新选取的监测数据开始，经过预处理和模型推断，最终形成能够在界面上直接呈现的状态结论。这样一来，算法就不再只是后台实验，而是直接参与系统的运行逻辑。",
            "一次典型的实时分析过程通常包括以下环节：系统首先读取最新批次监测记录或用户选定的数据集；随后按照建模阶段一致的规则进行预处理，保证特征语义保持统一；接着，由孤立森林模型对输入样本给出异常评分与异常标签；最后，再结合关键安全指标是否接近临界值、异常点是否在短时间内连续出现等业务条件，综合判定预警等级，并将结果显示在实时监测页面中。这种流程既保持了算法逻辑的一致性，也体现了面向业务的最终落地。",
            "这种设计之所以必要，是因为原始异常标签往往不足以直接支持现场决策。比如，一条记录虽然被判定为轻度异常，但若关键安全指标并未接近危险区间，系统可能只需将其标记为“需要关注”而不立即触发强预警；相反，如果连续多条记录都表现出较高异常评分，并且重要指标同步上升，那么系统就应更积极地提升告警级别。这种逻辑体现了灵敏度与稳定性之间的平衡要求。预警系统若过于迟钝，会遗漏风险；若过于敏感，则容易造成告警疲劳。",
            "从软件实现角度看，监测模块与预警模块之间通过后端返回的结构化结果实现联动。这些结果可以包含当前样本状态、异常评分、异常标签、统计汇总以及面向用户的文字提示，前端据此渲染图表、卡片、表格或高亮记录。因而在论文第五章中，可以将监测界面的截图与后端执行算法、生成预警结论的关键代码片段配套展示，从而形成“界面效果 + 实现逻辑”相互支撑的写法，这也更符合老师对编码实现章节的要求。",
        ],
    ),
    (
        "6. 基于真实测试数据的对比评估",
        [
            "系统测试是连接算法设计与应用可信度的重要环节。在本项目中，测试并不仅仅是页面能否打开、文件能否上传这样的一般功能检查，更重要的是验证算法对比模块能否在真实监测数据上给出有意义的结果，并进一步支撑系统预警目标。这里“真实测试数据”的使用尤为关键。人工构造数据虽然便于演示某种现象，但往往难以体现真实工业场景中的噪声结构、指标耦合关系以及运行波动特征。因此，本项目测试部分强调所使用数据来源于真实监测记录，以增强实验结论的可信度。",
            "对比评估的重点在于分析孤立森林相较于其他方法在当前任务中的实际表现。评价维度可以包括异常识别效果、对噪声数据的稳定性、运行效率以及异常结果与业务认知之间的一致程度。其目的并不是简单宣称某种算法在所有场景下都优于其他算法，而是说明在本项目所面对的煤矿预警任务中，孤立森林在检测灵敏度、实现复杂度和系统集成便利性之间提供了较为合理的平衡。若配合测试页面截图以及简洁的测试流程说明，结论会更加有说服力。",
            "一个较完整的测试过程通常包括：测试数据准备、参数配置、多个算法执行、结果可视化展示以及差异解释五个部分。数据准备用于确认测试集结构完整且来源真实；参数配置需要尽量保证比较公平，而非人为制造偏向；算法执行与可视化展示使用户能够通过表格、指标图或高亮样本直观看到不同方法的结果；差异解释则进一步说明为何最终选择孤立森林作为系统核心算法。在本项目中，算法对比模块的意义就在于，它让模型选择建立在实际实验观察之上，而不是停留在理论陈述层面。",
            "真实数据测试的结果还有另一个价值，即它能够把论文第六章和第七章自然衔接起来。第六章可以展示测试方法、测试截图与对比结论，第七章则可以进一步分析孤立森林机制如何在系统中发挥作用。通过这样的安排，论文不会把“系统实现”和“算法分析”割裂成彼此无关的两部分，而是让测试结果成为共同证据，既支撑软件系统的可靠性，也支撑算法嵌入方案的有效性。",
        ],
    ),
    (
        "7. 当前局限与后续改进方向",
        [
            "尽管本项目展示了将孤立森林算法集成到煤矿事故预警系统中的可行性，但仍存在若干需要客观认识的局限。首先是数据覆盖范围问题。真实监测数据虽然增强了研究真实性，但其时间跨度、设备状态和作业环境仍可能有限。如果不同矿井、不同生产阶段或更长时间周期内的运行模式发生明显变化，模型就可能需要重新训练或重新校准。这说明在实际部署中，必须关注数据漂移与场景适配，而不能默认一次训练得到的模型始终保持最优。",
            "第二个局限在于可解释性与决策支持深度。孤立森林能够指出某条记录具有异常性，但并不会像规则系统那样直接说明是哪个特征在何种业务意义上导致了该结论。对于安全管理类用户而言，解释能力十分重要，因为干预措施往往依赖于对告警原因的理解。当前项目通过监测展示和规则辅助判断在一定程度上弥补了这一不足，但后续仍可引入特征贡献分析、局部解释工具或趋势分解视图，以进一步提升系统的可用性。",
            "第三个局限是预警效果并不仅由算法单独决定，还与界面交互设计和业务处置流程密切相关。如果预警信息展示不够清晰，或者告警结果没有和实际处置机制建立联系，那么即便算法检测效果较好，也未必能转化为及时有效的行动。因此，后续改进还应包括异常趋势可视化、预警等级区分优化以及异常记录演化过程追踪等功能，使系统在日常监管中更加实用。",
            "未来工作方面，还可以探索将孤立森林与阈值规则、时序模型或专家知识约束结合起来，形成更稳健的混合策略。另一个值得研究的方向是在线更新机制，使系统能够随着新监测数据不断积累而逐步适应新的运行模式。此外，若能在不同矿井或不同工况下开展更大范围验证，也将有助于进一步检验该方法的泛化能力。总体而言，尽管项目仍有改进空间，但其已经提供了一个有意义的实践基础，即证明无监督异常检测算法可以与实际软件系统结合，用于支持煤矿监测中的早期风险识别与安全预警。",
        ],
    ),
]


def set_run_font(run, font_name, size_pt, east_asia=None, bold=False):
    run.font.name = font_name
    run.font.size = Pt(size_pt)
    run.bold = bold
    run._element.rPr.rFonts.set(qn("w:ascii"), font_name)
    run._element.rPr.rFonts.set(qn("w:hAnsi"), font_name)
    if east_asia:
        run._element.rPr.rFonts.set(qn("w:eastAsia"), east_asia)


def add_paragraph(doc, text, font_name, size_pt, east_asia=None, bold=False, align=None, space_after=0):
    p = doc.add_paragraph()
    if align is not None:
        p.alignment = align
    p.paragraph_format.line_spacing = 1.0
    p.paragraph_format.space_after = Pt(space_after)
    run = p.add_run(text)
    set_run_font(run, font_name, size_pt, east_asia=east_asia, bold=bold)
    return p


def add_section(doc, heading, paragraphs, language):
    if language == "en":
        add_paragraph(doc, heading, "Times New Roman", 10.5, bold=True, space_after=3)
        for text in paragraphs:
            p = add_paragraph(doc, text, "Times New Roman", 10.5)
            p.paragraph_format.first_line_indent = Cm(0.74)
    else:
        add_paragraph(doc, heading, "宋体", 12, east_asia="宋体", bold=True, space_after=3)
        for text in paragraphs:
            p = add_paragraph(doc, text, "宋体", 12, east_asia="宋体")
            p.paragraph_format.first_line_indent = Cm(0.74)


def main():
    doc = Document()
    section = doc.sections[0]
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.0)
    section.right_margin = Cm(2.5)

    normal_style = doc.styles["Normal"]
    normal_style.paragraph_format.line_spacing = 1.0
    normal_style.paragraph_format.space_after = Pt(0)

    add_paragraph(doc, "附录Ⅰ 英文相关项目资料翻译", "宋体", 14, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)

    add_paragraph(doc, "英文原文", "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)
    add_paragraph(doc, EN_TITLE, "Times New Roman", 12, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)
    for heading, paragraphs in ENGLISH_SECTIONS:
        add_section(doc, heading, paragraphs, "en")

    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)

    add_paragraph(doc, "中文翻译", "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)
    add_paragraph(doc, CN_TITLE, "宋体", 12, east_asia="宋体", bold=True, align=WD_ALIGN_PARAGRAPH.CENTER, space_after=6)
    for heading, paragraphs in CHINESE_SECTIONS:
        add_section(doc, heading, paragraphs, "cn")

    doc.save(OUTPUT_PATH)
    print(OUTPUT_PATH)


if __name__ == "__main__":
    main()
