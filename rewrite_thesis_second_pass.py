from docx import Document
from docx.oxml.ns import qn


DOC_PATH = r"D:\资料\毕设\基于孤立森林算法的煤矿事故预警系统-论文.docx"


REPLACEMENTS = {
    32: "针对传统煤矿安全监测主要依赖固定阈值报警、难以及时识别多指标耦合异常的问题，本文围绕毕业设计项目完成了一套基于孤立森林算法的煤矿事故预警系统。系统采用 B/S 架构，前端使用 Vue.js 构建业务页面与监测界面，后端基于 Spring Boot 实现数据管理、异常分析和结果返回，并结合 WebSocket 完成实时预警信息推送。论文依次完成了需求分析、系统设计、编码实现与系统测试，构建了煤矿信息管理、监测数据管理、实时监测、事故与人员管理、算法对比评估等功能模块。核心工作是在后端独立实现孤立森林异常检测逻辑，并将其与规则引擎结合，用于对多维监测数据进行异常评分、风险分级和预警提示。测试结果表明，系统能够完成真实煤矿监测数据的导入、模型评估和结果展示，在实时监测场景下也能够输出异常分数和分级预警信息。总体来看，本文所完成的系统验证了孤立森林算法在煤矿事故早期识别中的应用可行性，也为煤矿安全管理由事后处置向事前预警延伸提供了实现参考。",
    38: "To overcome the limitation that traditional coal mine safety monitoring systems mainly depend on fixed threshold alarms and are weak in identifying coupled anomalies across multiple indicators, this thesis develops a coal mine accident early warning system based on the Isolation Forest algorithm. The system adopts a B/S architecture, with Vue.js used to build business pages and monitoring views on the front end, and Spring Boot used on the back end to support data management, anomaly analysis, and result delivery. WebSocket is further integrated to push warning information in real time. The thesis completes the full process of requirements analysis, system design, coding implementation, and system testing, and implements modules for coal mine information management, monitoring data management, real-time monitoring, accident and personnel management, and algorithm comparison evaluation. The key contribution is the back-end implementation of the Isolation Forest anomaly detection logic and its integration with a rule engine for anomaly scoring, risk grading, and warning generation on multi-dimensional monitoring data. Test results show that the system can import real coal mine monitoring data, execute model evaluation, and display comparative results, while also producing anomaly scores and tiered warnings in the real-time monitoring scenario. In summary, the completed system verifies the practical feasibility of applying Isolation Forest to early identification of coal mine accident risks and provides an implementation-oriented reference for shifting coal mine safety management from post-event response toward pre-event warning.",
    134: "煤炭生产长期伴随着瓦斯、火灾、透水、顶板变形等多类安全风险，井下环境复杂且监测指标之间存在明显联动关系，一旦处置不及时，极易造成严重后果。现有煤矿安全监测系统虽然已经能够依赖传感器实现连续采集，但在预警层面仍以单指标阈值判断为主。当某项指标明确超限时系统可以报警，可在多个指标同步轻微偏移、风险尚处于积累阶段时，传统方式往往难以及时识别，这使得预警结果容易停留在“事后触发”而非“事前发现”的层面。[1-3]",
    135: "随着物联网、工业互联网和智能分析技术逐步进入矿山安全领域，利用监测数据主动识别异常状态已经成为煤矿预警系统的重要发展方向。相比依赖大量事故标签的监督学习方法，孤立森林更适合当前煤矿场景中“正常数据多、明确异常样本少”的特点，能够从多维监测记录中识别偏离常态分布的可疑状态。因此，将异常检测算法与煤矿监测业务结合，开发具备数据管理、实时分析和分级预警能力的系统，不仅具有现实应用需求，也具有较强的工程实践价值。",
    137: "本课题围绕“基于孤立森林算法的煤矿事故预警系统”展开，研究目的与实际意义主要体现在以下两个方面：",
    138: "第一，面向煤矿安全监测业务提升预警的主动性和针对性。",
    139: "系统把瓦斯、温度、通风率、风速以及设备状态等多维监测信息统一纳入分析过程，通过孤立森林识别偏离正常工况的异常样本，再结合业务规则输出风险等级和预警建议。这样不仅能够保留对强安全约束指标的直接报警能力，还能够增强对复合型、渐进型风险的识别效果，从而把安全管理的关注点尽量前移。",
    140: "第二，探索异常检测算法在工业预警系统中的工程化实现路径。",
    141: "本课题并不是单纯停留在算法验证层面，而是把孤立森林算法真正嵌入到完整的 B/S 架构系统中，打通了数据接入、模型计算、实时推送、页面展示和算法评估等环节。通过这一过程，论文形成了一套较完整的实现方案，可为类似智能预警系统的设计与开发提供参考。",
    143: "当前煤矿安全预警相关研究大体可以归纳为两条路径：一类强调传感网络、监测平台和信息集成能力的提升；另一类则更加关注利用数据分析方法增强预警的智能化水平。",
    144: "在传统系统建设方面，基于传感器网络的监测平台已经较为普遍，但很多系统的预警逻辑仍以阈值判断为主，能够发现显性超限，却较难处理多指标共同变化所形成的隐性风险。在智能分析方面，国内外已有研究尝试将支持向量机、神经网络等方法用于故障诊断和安全预警。[1][4-5]不过，这类方法通常依赖较多带标签样本，而煤矿事故样本本身数量有限、分布不均，导致其在实际场景中的推广受到一定限制。",
    145: "孤立森林作为一种典型的无监督异常检测方法，自提出以来已在网络安全、金融风控和设备监测等领域得到广泛应用。[6-8]近年来，相关思路也开始被引入工业安全场景。在煤矿领域，已有研究关注该算法对异常监测数据的识别能力，但多数工作仍集中在离线实验或单一分析任务中。相比之下，把孤立森林作为核心分析引擎，进一步整合到具备业务管理、实时通信和结果展示能力的 Web 预警系统中，仍然具有较大的实践空间，这也是本文开展系统设计与实现的主要出发点。",
    147: "本文围绕该系统的设计、实现与测试展开，正文主要内容安排如下：",
    148: "第一章为绪论，说明课题背景、研究意义、相关研究现状以及论文整体写作思路。",
    149: "第二章介绍论文涉及的相关技术与理论基础，主要包括孤立森林算法原理、WebSocket 实时通信以及系统开发所采用的前后端与数据库技术。",
    150: "第三章结合项目目标对系统需求进行分析，明确主要功能、数据组织和业务使用场景。",
    151: "第四章给出系统设计方案，说明总体架构、数据库设计以及核心算法与评估框架的设计思路。",
    152: "第五章与第六章分别对应系统编码实现和系统测试，前者重点展示主要模块及关键后端代码，后者说明真实数据条件下的测试方法、测试步骤和结果分析。",
    153: "第七章进一步讨论孤立森林算法在系统中的应用方式、实验结果及其与预警业务流程的融合关系，最后由结束语对全文工作和后续改进方向进行总结。",
    261: "本系统采用典型的 B/S 架构，并按照前后端分离的方式组织实现。前端基于 Vue.js 负责页面交互、图表展示和监测信息呈现，后端基于 Spring Boot 提供 RESTful API 与实时推送服务，底层数据则由 MySQL 统一存储。结合本项目的实现内容，系统总体上可划分为展示层、业务层、算法层和数据层四个部分。展示层负责向用户呈现业务数据与预警结果；业务层处理登录认证、数据管理和接口调度；算法层承担孤立森林分析、规则评分和对比评估任务；数据层完成基础数据和评估数据的持久化管理。四层之间既相互分工，又通过接口和数据流保持协同，从而支撑整个预警系统稳定运行。如图所示：",
    265: "结合前文需求分析和实际开发内容，系统最终划分为以下几个主要功能模块：",
    266: "（1）用户管理模块：负责用户注册、登录和身份校验，结合 JWT 令牌机制控制不同角色的访问权限。",
    267: "（2）煤矿信息管理模块：维护煤矿名称、位置、产能、联系方式和运行状态等基础档案，为其他业务模块提供关联对象。",
    268: "（3）监测数据管理模块：面向井下监测记录的查询、筛选和导入，支持按煤矿、时间范围和预警等级进行管理，并为模型训练提供数据来源。",
    269: "（4）实时监测模块：通过 WebSocket 持续接收并展示监测结果，把异常分数、风险等级和预警提示实时反馈到前端页面。",
    270: "（5）事故信息管理模块：记录事故类型、严重程度、人员伤亡、经济损失和处理状态等内容，支撑事故查询与统计分析。",
    271: "（6）安全检查管理模块：维护安全检查时间、检查人员、检查结论、隐患数量和整改状态等信息，服务于日常安全管理。",
    272: "（7）人员管理模块：保存工作人员的岗位、部门、联系方式和在岗状态等数据，用于煤矿基础人员信息维护。",
    274: "从实现技术上看，前端主要采用 Vue.js 3、Element Plus、ECharts 和 Axios 组织页面与交互逻辑；后端使用 Spring Boot、MyBatis-Plus、MySQL、WebSocket 和 JWT 构建业务接口与实时通信能力；算法部分则在项目内部手动实现孤立森林，不依赖外部机器学习框架。这样的技术组合既能满足毕业设计项目的开发难度要求，也便于把算法逻辑和业务流程较紧密地结合起来。如图所示：",
    279: "本系统的核心数据对象包括煤矿、人员、监测数据、事故、安全检查以及算法评估所需的训练集和测试集等实体。整体关系上，煤矿与监测数据、人员、事故和安全检查之间均表现为一对多联系；评估训练集与评估测试集则相对独立，用于算法测试过程，不直接参与实时监测结果展示。通过这种实体划分，系统既能够支持日常业务管理，也能满足算法实验所需的数据组织要求。如图所示：",
    283: "CDM 主要从煤矿安全监测业务的角度抽象系统对象及其关系。以煤矿实体为中心，监测数据、事故记录、安全检查和工作人员等实体围绕其展开，反映出一座煤矿在实际运行中会对应多条监测记录、多次安全检查以及多名工作人员等业务特征。与此同时，系统还把用于算法评估的训练数据集和测试数据集单独划分出来，使实验过程与实时监测数据在业务层面保持区分。这样的概念设计既符合煤矿场景的实际语义，也为后续逻辑建模和物理建模奠定了基础。",
    288: "PDM 则把概念模型进一步落实为 MySQL 中的具体表结构，明确各表字段、主键、数据类型和约束关系。例如，evaluation_train 表和 evaluation_test 表保存算法评估所需样本，coal_mine_id 通过外键与煤矿信息表建立关联，高频筛选字段上建立索引以提升按煤矿、按时间查询时的访问效率。相比概念模型，PDM 更强调数据库实现细节，其作用在于把业务对象真正转化为可落地的数据存储结构。",
    293: "孤立森林异常检测算法是本系统预警能力的核心组成部分。系统没有把算法停留在理论介绍层面，而是围绕煤矿监测业务在后端完成了从特征组织、模型训练到异常评分的完整实现，其主要内容包括以下几个部分：",
    295: "每棵孤立树都可以看作对训练样本进行随机划分的一棵二叉树，其构建思路如下：",
    296: "步骤1：从训练样本中抽取固定规模的子样本，作为当前孤立树的建树数据。",
    297: "步骤2：在特征集中随机选择一维作为当前节点的划分依据。",
    298: "步骤3：根据该特征的取值范围随机生成切分点。",
    299: "步骤4：按照切分点把样本划分到左右子树，继续递归执行同样的过程。",
    300: "步骤5：当达到最大深度，或节点中的样本已无法继续有效划分时，停止递归并形成叶子节点。",
    301: "最大深度计算公式为：maxDepth = ceil(log₂(样本数))，并在实现中设置了上限 20。",
    302: "上述过程说明，孤立树并不追求传统决策树意义上的最优划分，而是依靠随机隔离机制放大异常样本更容易被提前分离的特征。如图所示：",
    313: "本系统围绕煤矿安全预警业务设计了 19 维特征向量，主要覆盖气体监测、环境监测、通风监测、顶板与水害监测以及设备运行状态等多个方面，具体指标如表 4.1 所示。",
    315: "系统并未直接把孤立森林原始得分作为最终预警依据，而是进一步设计了综合评分机制：",
    318: "其中，加权规则分数根据关键指标的危险区间分段计算，例如瓦斯浓度、一氧化碳浓度和通风率等一旦接近危险阈值，就会在综合分值中体现更高权重。这样的设计有助于在保留模型检测能力的同时兼顾煤矿安全规则的业务约束。",
    320: "根据综合异常分数与规则命中情况，系统将风险划分为五个等级，以便在页面上进行颜色标识和分层提示：",
    323: "为了验证孤立森林在本项目场景下相对于其他方法的适用性，系统另外设计了一个独立的算法对比评估框架。",
    325: "评估框架使用单独创建的孤立森林模型实例，与实时监测模块中持续运行的模型完全分离。这样处理的目的，是避免测试阶段导入的训练数据影响实时预警模型状态，使在线业务和离线评估能够并行存在而互不干扰。",
    331: "评估流程主要包括以下几个环节：首先上传训练 CSV 至 evaluation_train 表，再上传带标签的测试 CSV 至 evaluation_test 表；随后从训练表中加载样本，创建独立的孤立森林实例完成训练，并同步计算 Z-Score 所需的统计量；之后遍历测试样本，分别调用孤立森林、阈值规则和 Z-Score 三种方法得到预测结果；最后把预测结果与标准答案进行比对，统计 TP、FP、TN、FN，并计算精确率、召回率、F1 分数和准确率等指标。如图所示：",
    335: "系统在评估页面中输出以下几类指标，用于比较不同方法的识别效果：",
    337: "其中，TP 表示正确识别出的异常样本数，FP 表示误报数，TN 表示正确识别出的正常样本数，FN 表示漏报数。这些指标共同用于描述模型在异常检测任务中的综合表现。",
    339: "为了保证评估结果具备可解释依据，系统中的标准答案设置主要来自以下两个方面：",
    340: "一类是测试 CSV 中具有明显阈值超标特征的样本，这部分标签依据《煤矿安全规程》中对应的安全阈值确定，例如瓦斯浓度达到或超过规定报警范围时可直接判定为异常。",
    341: "另一类是多维联合偏移但不一定表现为单指标极端超限的样本，这部分标签依托数据整理阶段保留的异常标记，用于反映复合型异常工况。",
    342: "在文件导入阶段，CSV 最后一列的 event_label 会被映射为系统中的 is_anomaly 和 anomaly_type 字段，从而为后续算法评估提供统一的标准答案来源。",
    497: "本文围绕基于孤立森林算法的煤矿事故预警系统完成了从需求分析、系统设计、编码实现到测试验证的完整毕业设计工作。系统采用 Spring Boot 与 Vue 组成前后端分离架构，以 MySQL 作为数据存储基础，并结合 WebSocket 实现监测结果的实时推送。在功能层面，论文完成了煤矿信息管理、监测数据管理、实时监测、事故管理、安全检查、人员管理以及算法对比评估等模块的设计与实现，形成了一套较完整的煤矿事故预警平台。",
    498: "在核心技术实现上，本文把孤立森林算法落实到系统后端，用于对井下多维监测数据进行异常识别，并通过规则引擎补充关键安全指标的业务约束。系统不仅能够输出异常分数、风险等级和预警建议，还能够在独立评估模块中对孤立森林、阈值规则和 Z-Score 三种方法进行统一测试。基于真实公开煤矿监测数据的测试结果表明，系统可以完成数据导入、模型运行、指标计算和结果展示等主要流程，说明该方案具备一定的工程可行性和应用参考价值。",
    499: "同时也应看到，当前系统仍存在一些需要继续完善的地方。首先，现阶段可用于训练与测试的数据规模仍然有限，数据覆盖工况还不够丰富，这会影响模型对边缘异常和复杂异常模式的识别稳定性。其次，孤立森林参数、特征权重和风险阈值主要依据当前实验结果与工程经验设定，后续仍需在更大范围数据上进一步验证和优化。再次，系统虽然已经能够给出分级预警结果，但对异常成因的解释还不够细化，在辅助管理人员进行深层次判断方面仍有提升空间。",
    500: "后续工作可以围绕四个方向继续展开：一是持续扩充真实煤矿监测数据，增强训练样本的代表性；二是进一步优化模型参数与特征选择，提高异常检测的精确率和召回率；三是补充异常来源分析与趋势解释能力，增强预警结果的可理解性；四是结合更多实际业务流程完善系统部署与运行机制。总体而言，本文完成的工作已经为孤立森林算法在煤矿事故预警场景中的落地应用提供了较为完整的实现基础，也为后续研究和工程扩展留出了明确方向。",
}


def replace_text_keep_basic_format(paragraph, new_text):
    font_name = None
    font_size = None
    bold = None
    italic = None
    underline = None
    east_asia = None

    if paragraph.runs:
        run = paragraph.runs[0]
        font_name = run.font.name
        font_size = run.font.size
        bold = run.bold
        italic = run.italic
        underline = run.underline
        rpr = run._element.rPr
        if rpr is not None and rpr.rFonts is not None:
            east_asia = rpr.rFonts.get(qn("w:eastAsia"))

    paragraph.text = new_text

    if paragraph.runs:
        run = paragraph.runs[0]
        if font_name:
            run.font.name = font_name
            run._element.rPr.rFonts.set(qn("w:ascii"), font_name)
            run._element.rPr.rFonts.set(qn("w:hAnsi"), font_name)
        if east_asia:
            run._element.rPr.rFonts.set(qn("w:eastAsia"), east_asia)
        if font_size:
            run.font.size = font_size
        if bold is not None:
            run.bold = bold
        if italic is not None:
            run.italic = italic
        if underline is not None:
            run.underline = underline


def main():
    doc = Document(DOC_PATH)
    for idx, text in REPLACEMENTS.items():
        replace_text_keep_basic_format(doc.paragraphs[idx], text)
    doc.save(DOC_PATH)
    print(f"updated {len(REPLACEMENTS)} paragraphs")


if __name__ == "__main__":
    main()
