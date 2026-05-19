from __future__ import annotations

import importlib.util
import shutil
from pathlib import Path

from docx import Document
from docx.oxml.ns import qn


BASE_DIR = Path(__file__).resolve().parent
OUTPUT_NAME = "润色降重.docx"

# Apply broad rewrites first, then citation repairs, then targeted polishing.
SCRIPT_CHAIN = [
    ("rewrite_thesis_second_pass.py", "REPLACEMENTS"),
    ("rewrite_thesis_third_pass.py", "REPLACEMENTS"),
    ("rewrite_thesis_chapters_5_7.py", "REPLACEMENTS"),
    ("restore_citations.py", "UPDATES"),
    ("polish_thesis_selected_sections.py", "REPLACEMENTS"),
]

SOURCE_CANDIDATES = [
    "基于孤立森林算法的煤矿事故预警系统-论文-点击跳转修复版.docx",
    "基于孤立森林算法的煤矿事故预警系统-论文.docx",
    "基于孤立森林算法的煤矿事故预警系统-论文-第三轮降重前备份.docx",
    "基于孤立森林算法的煤矿事故预警系统-论文-降重前备份-polished.docx",
    "基于孤立森林算法的煤矿事故预警系统-论文-降重前备份.docx",
]


def load_mapping(script_name: str, attr_name: str) -> dict[int, str]:
    path = BASE_DIR / script_name
    spec = importlib.util.spec_from_file_location(path.stem, str(path))
    if spec is None or spec.loader is None:
        raise RuntimeError(f"Unable to load script: {script_name}")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    data = getattr(module, attr_name)
    if not isinstance(data, dict):
        raise TypeError(f"{script_name}:{attr_name} is not a dict")
    return data


def choose_source() -> Path:
    for name in SOURCE_CANDIDATES:
        path = BASE_DIR / name
        if path.exists():
            return path
    raise FileNotFoundError("No source thesis DOCX found.")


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


def build_replacements() -> tuple[dict[int, str], list[tuple[str, int]]]:
    merged: dict[int, str] = {}
    stats: list[tuple[str, int]] = []
    for script_name, attr_name in SCRIPT_CHAIN:
        mapping = load_mapping(script_name, attr_name)
        merged.update(mapping)
        stats.append((script_name, len(mapping)))
    return merged, stats


def main() -> None:
    source_path = choose_source()
    output_path = BASE_DIR / OUTPUT_NAME

    replacements, stats = build_replacements()

    shutil.copyfile(source_path, output_path)
    doc = Document(str(output_path))

    if max(replacements) >= len(doc.paragraphs):
        raise IndexError(
            f"Replacement index {max(replacements)} exceeds paragraph count {len(doc.paragraphs)}"
        )

    for idx in sorted(replacements):
        replace_text_keep_basic_format(doc.paragraphs[idx], replacements[idx])

    doc.save(str(output_path))

    print(f"source={source_path.name}")
    print(f"output={output_path.name}")
    print(f"paragraphs={len(doc.paragraphs)}")
    print(f"unique_updates={len(replacements)}")
    for script_name, count in stats:
        print(f"applied={script_name}:{count}")


if __name__ == "__main__":
    main()
