from __future__ import annotations

import shutil
from pathlib import Path

from docx import Document
from docx.oxml.ns import qn


SOURCE_SUFFIX = "\u964d\u91cd\u524d\u5907\u4efd.docx"
EXCLUDE_MARKERS = ["\u7b2c\u4e8c\u8f6e", "\u7b2c\u4e09\u8f6e"]

REPLACEMENTS = {
    424: (
        "本章测试所用数据并非人工构造样本，也不是系统在运行阶段随机生成的模拟数据，"
        "而是基于公开煤矿监测数据整理得到的实验数据。具体而言，`sample_coal_data.csv` "
        "与 `sample_coal_data2.csv` 均由 IJCRS'15 数据挑战赛公开的波兰煤矿监测数据进一步筛选与整理而来[15]。"
        "该数据集记录了真实矿井环境下多种传感器的连续监测参数，因此能够为本文的异常检测实验提供较为接近实际工况的数据基础。"
    ),
    425: (
        "考虑到本系统的任务目标是面向煤矿事故预警开展异常识别，本文没有直接照搬原始数据集的全部字段，"
        "而是结合预警业务需求选取了瓦斯浓度、一氧化碳浓度、氧气浓度、温度、湿度、气压、通风率、风速以及事件标签等关键变量，"
        "并据此整理为适用于系统测试的 CSV 文件。其中，特征字段主要用于模型训练与预测，事件标签用于测试阶段的结果对照和效果验证。"
        "[建议补引：若字段筛选依据参考了行业标准、课程要求或导师指定文献，可在本句后补充对应来源]"
    ),
    426: (
        "从数据处理流程来看，本文使用的数据既保留了公开数据集的真实监测背景，"
        "又经过了面向本系统任务的字段整理与格式转换，因此更适合作为算法评估与系统测试的输入。"
        "基于这一点，可以认为本章实验数据在来源上具有可追溯性，在用途上能够支撑后续测试结论的形成。测试数据字段如表所示："
    ),
    446: (
        "测试结果表明，算法对比评估模块可以稳定完成真实数据导入、模型训练、测试执行与结果展示等环节，"
        "说明本系统在评估场景下已经形成较完整的运行闭环。与此同时，系统界面能够对不同方法的输出结果进行统一展示，"
        "并自动给出最佳方法判定，这为后续实验比较和论文分析提供了直接依据。"
    ),
    447: (
        "从结果内容来看，系统能够同步输出孤立森林、阈值规则引擎和 Z-Score 三种方法的 "
        "F1 分数、精确率、召回率、准确率以及 TP、FP、FN 等指标，因此不仅可以判断某一种方法“是否可用”，"
        "还可以进一步比较其误报与漏报特征。对于本文而言，这种统一评估方式的价值在于："
        "它把算法效果的讨论建立在同一测试集和同一指标体系上，使不同方法之间的差异具有更直接的可比性。"
    ),
    448: (
        "结合第六章使用的真实公开煤矿监测数据来源[15]，本次测试得到的结论相较于仅基于模拟数据的验证更具参考意义。"
        "需要说明的是，当前结果能够证明系统具备基于真实数据开展异常检测实验的能力，但并不意味着模型已经覆盖全部复杂工况。"
        "因而，本章结论更适合被理解为对系统可运行性与算法有效性的阶段性验证，而不是对实际部署效果的最终判定。测试结果如图所示："
    ),
    479: (
        "为检验孤立森林算法在煤矿事故预警场景中的适用性，本文依托系统中的算法对比评估模块开展了对照实验。"
        "实验所使用的训练集与测试集均整理自 IJCRS'15 公开的波兰煤矿监测数据[15]，"
        "具体处理流程与第六章保持一致，即先导入训练数据与测试数据，再分别运行孤立森林、阈值规则引擎和 "
        "Z-Score 三种方法，并在同一评价框架下输出结果。"
    ),
    480: "根据系统输出结果，孤立森林算法在本次实验中的主要评价指标如表所示：",
    482: (
        "从实验结果看，孤立森林算法在本系统中的精确率达到 90.2%，说明模型给出的多数异常报警与真实异常较为一致，"
        "误报数量相对可控；同时，其 F1 分数为 71.6%，表明在兼顾精确率与召回率的情况下，该方法仍保持了较好的综合表现。"
        "因此，在当前实验设置下，系统将孤立森林判定为三种方法中的最佳方案。"
    ),
    483: (
        "进一步分析其表现原因，可以发现孤立森林的优势并不在于对某一单项指标设置更严格阈值，"
        "而在于它能够利用样本在多维特征空间中的整体分布来识别异常[6][7]。当瓦斯、温度、通风等指标分别只出现轻微偏移，"
        "但组合起来已经体现出异常趋势时，单一阈值方法可能因为各指标尚未单独越界而无法及时报警；相比之下，"
        "孤立森林更容易捕捉这类由多维偏移共同构成的复合异常。对于煤矿预警这类强调早期识别和综合研判的任务而言，"
        "这一点尤其重要。[建议补引：若本段还需补充“煤矿多源监测耦合风险”的领域依据，可优先从现有文献[1]-[5]中选择最贴切者]"
    ),
    484: (
        "当然，召回率和 FN 指标也说明当前模型仍存在一定漏报现象。"
        "这意味着系统虽然在降低误报方面表现较好，但对部分边缘异常或渐进异常的捕捉能力仍有提升空间。"
        "后续可从扩大训练样本规模、优化特征选择、补充更贴近实际工况的历史监测数据等方面继续改进，"
        "以增强模型对复杂异常模式的识别能力。算法实验结果如图所示："
    ),
}


def locate_source(base_dir: Path) -> Path:
    for path in base_dir.glob("*.docx"):
        if path.name.startswith("~$"):
            continue
        if not path.name.endswith(SOURCE_SUFFIX):
            continue
        if any(marker in path.name for marker in EXCLUDE_MARKERS):
            continue
        return path
    raise FileNotFoundError("Could not locate the target thesis backup DOCX.")


def replace_text_keep_basic_format(paragraph, new_text: str) -> None:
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


def main() -> None:
    base_dir = Path(__file__).resolve().parent
    source_path = locate_source(base_dir)
    output_path = source_path.with_name(f"{source_path.stem}-polished.docx")

    shutil.copyfile(source_path, output_path)

    doc = Document(str(output_path))
    for idx, new_text in REPLACEMENTS.items():
        replace_text_keep_basic_format(doc.paragraphs[idx], new_text)
    doc.save(str(output_path))

    print(f"source={source_path.name}")
    print(f"output={output_path.name}")
    print(f"updated={len(REPLACEMENTS)}")


if __name__ == "__main__":
    main()
