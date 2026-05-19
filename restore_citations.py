import sys
from docx import Document
from docx.oxml.ns import qn


DOC_PATH = r"D:\资料\毕设\基于孤立森林算法的煤矿事故预警系统-论文.docx"


UPDATES = {
    135: "随着物联网、工业互联网和智能分析技术逐步进入矿山安全领域，利用监测数据主动识别异常状态已经成为煤矿预警系统的重要发展方向。相比依赖大量事故标签的监督学习方法，孤立森林更适合当前煤矿场景中“正常数据多、明确异常样本少”的特点，能够从多维监测记录中识别偏离常态分布的可疑状态。因此，将异常检测算法与煤矿监测业务结合，开发具备数据管理、实时分析和分级预警能力的系统，不仅具有现实应用需求，也具有较强的工程实践价值。[4-8]",
    143: "当前煤矿安全预警相关研究大体可以归纳为两条路径：一类强调传感网络、监测平台和信息集成能力的提升；另一类则更加关注利用数据分析方法增强预警的智能化水平。[1-5]",
    158: "从应用角度看，孤立森林具有几个适合本系统的特点：一是无需大量已标注事故样本，便于在真实煤矿监测场景下落地；二是训练和检测效率较高，适合接入实时分析链路；三是对多维特征有较好的适应性，能够识别由多个指标共同偏移形成的复合异常；四是参数结构相对清晰，便于与系统中的业务规则和预警逻辑结合。[6-9]",
    160: "孤立森林由多棵孤立树（Isolation Tree，简称 iTree）组成。单棵孤立树本质上是一棵通过随机划分不断缩小样本范围的二叉树，其基本构建过程可以概括为以下几个步骤：[6-7]",
    165: "由于每棵树的分裂特征和切分位置都带有随机性，因此不同孤立树会形成不同的划分路径。正是这种随机隔离机制，使异常样本更容易在较浅层被分离出来，最终由多棵树的综合结果共同反映样本的异常程度。[6-7]",
    167: "在孤立树中，样本越早被隔离，通常越可能是异常点。为此，算法使用路径长度来描述样本从根节点走到叶子节点所经历的划分次数，并在多棵树上计算平均路径长度。异常分数 s(x,n) 的计算公式如下：[7]",
    169: "其中，E(h(x)) 表示样本 x 在全部孤立树上的平均路径长度，c(n) 表示给定样本规模下的标准化路径长度期望值，其计算公式为：[7]",
    174: "孤立森林的构建可以理解为“多棵随机孤立树的集成”。在本项目实现中，其基本过程如下：[6-7]",
    179: "进入检测阶段后，待测样本会依次通过森林中的各棵孤立树，系统根据平均路径长度计算异常分数，再结合业务阈值与规则逻辑给出最终预警结论。因此，森林构建不仅是算法训练步骤，也直接关系到后续实时预警结果的稳定性。[6-7]",
    183: "对于煤矿事故预警系统而言，WebSocket 的价值主要体现在三点：一是减少频繁轮询带来的额外请求开销；二是缩短监测结果从后端到前端页面的传递延迟；三是支持服务器在异常检测完成后立即推送预警信息，从而提升实时监测页面的响应性。[10]",
    184: "本项目中的实时监测大屏正是依赖 WebSocket 完成后端分析结果的即时推送。当系统检测到监测值异常、风险等级变化或需要更新页面状态时，后端会把最新结果主动发送给前端订阅客户端，管理人员无需手动刷新页面即可看到监测变化与预警提示。[10]",
    186: "WebSocket 在本系统中的工作流程可概括为以下几个环节：[10]",
    194: "在本项目中，选择 Vue.js 的主要原因在于其组件组织清晰、状态更新直观，并且便于与图表组件和接口请求模块结合。借助响应式机制，前端页面能够较自然地根据后端返回结果更新统计卡片、表格内容和监测图表，从而提高页面交互效率。[11]",
    198: "在工程实现层面，Spring Boot 提供了统一的项目组织方式，便于把控制层、服务层、持久层和算法逻辑分开管理。同时，它也方便集成 WebSocket、定时任务、拦截器和文件上传等功能，这些能力都在本系统中得到了实际使用。[13]",
    199: "本系统后端以 Spring Boot 为核心框架，采用 MyBatis-Plus 完成数据库访问，通过 JWT 与自定义拦截器实现登录认证控制，并在此基础上封装实时监测、数据管理和算法评估等接口服务。这样的实现方式比单纯介绍框架特性更贴近本项目的实际开发场景。[13]",
    204: "对于具有时间序列特征的监测数据，系统没有额外引入独立时序数据库，而是结合 MySQL 表结构和索引策略完成存储与查询。通过在煤矿编号、监测时间等高频字段上建立索引，系统可以较好地支持按煤矿筛选、按时间区间查询以及历史数据统计分析等业务需求。[14]",
    425: "结合本系统的异常检测需求，论文在原始公开数据基础上筛选并整理了与预警任务关系最密切的字段，包括瓦斯浓度、一氧化碳浓度、氧气浓度、温度、湿度、气压、通风率、风速和事件标签等信息。整理后的两份 CSV 文件分别用于训练阶段和测试阶段，从而保证模型学习和效果验证都建立在真实数据基础之上。[15]",
    426: "因此，本章所用数据文件可以视为“来源真实、字段经项目需求整理后的煤矿监测实验数据”。这类数据既保留了公开真实数据集的客观性，又满足了系统测试模块对输入结构的要求。测试数据字段说明如表所示：[15]",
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
    input_path = DOC_PATH
    output_path = DOC_PATH
    if len(sys.argv) >= 2:
        input_path = sys.argv[1]
    if len(sys.argv) >= 3:
        output_path = sys.argv[2]

    doc = Document(input_path)
    for idx, text in UPDATES.items():
        replace_text_keep_basic_format(doc.paragraphs[idx], text)
    doc.save(output_path)
    print(f"updated {len(UPDATES)} paragraphs -> {output_path}")


if __name__ == "__main__":
    main()
