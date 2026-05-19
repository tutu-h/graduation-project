import copy
import re
import sys
import zipfile
from pathlib import Path
from xml.etree import ElementTree as ET


W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
XML_NS = "http://www.w3.org/XML/1998/namespace"
NS = {"w": W_NS}

ET.register_namespace("w", W_NS)


CITATION_RE = re.compile(r"\[(\d+)(?:-(\d+))?\]")
REF_ENTRY_RE = re.compile(r"^\[(\d+)\]\s+")


def w_tag(name: str) -> str:
    return f"{{{W_NS}}}{name}"


def paragraph_text(p):
    return "".join(t.text or "" for t in p.findall(".//w:t", NS))


def make_run(text: str, hyperlink: bool = False):
    run = ET.Element(w_tag("r"))
    if hyperlink:
        rpr = ET.SubElement(run, w_tag("rPr"))
        rstyle = ET.SubElement(rpr, w_tag("rStyle"))
        rstyle.set(w_tag("val"), "Hyperlink")
    t = ET.SubElement(run, w_tag("t"))
    if text.startswith(" ") or text.endswith(" "):
        t.set(f"{{{XML_NS}}}space", "preserve")
    t.text = text
    return run


def rebuild_paragraph_with_links(p, text: str):
    ppr = None
    for child in list(p):
        if child.tag == w_tag("pPr"):
            ppr = copy.deepcopy(child)
        p.remove(child)

    if ppr is not None:
        p.append(ppr)

    cursor = 0
    for match in CITATION_RE.finditer(text):
        if match.start() > cursor:
            p.append(make_run(text[cursor:match.start()], hyperlink=False))
        citation_text = match.group(0)
        ref_num = match.group(1)
        hyperlink = ET.Element(w_tag("hyperlink"))
        hyperlink.set(w_tag("anchor"), f"Ref{ref_num}")
        hyperlink.set(w_tag("history"), "1")
        hyperlink.append(make_run(citation_text, hyperlink=True))
        p.append(hyperlink)
        cursor = match.end()

    if cursor < len(text):
        p.append(make_run(text[cursor:], hyperlink=False))


def add_reference_bookmark(p, ref_num: str, bookmark_id: int):
    first_run = None
    for child in list(p):
        if child.tag == w_tag("r"):
            first_run = child
            break
    if first_run is None:
        return False

    bookmark_name = f"Ref{ref_num}"
    start = ET.Element(w_tag("bookmarkStart"))
    start.set(w_tag("id"), str(bookmark_id))
    start.set(w_tag("name"), bookmark_name)

    end = ET.Element(w_tag("bookmarkEnd"))
    end.set(w_tag("id"), str(bookmark_id))

    children = list(p)
    idx = children.index(first_run)
    p.insert(idx, start)
    p.insert(idx + 2, end)
    return True


def process_document_xml(xml_bytes: bytes) -> bytes:
    root = ET.fromstring(xml_bytes)
    body = root.find("w:body", NS)
    paragraphs = [child for child in list(body) if child.tag == w_tag("p")]

    first_ref_index = None
    for i, p in enumerate(paragraphs):
        text = paragraph_text(p).strip()
        if REF_ENTRY_RE.match(text):
            first_ref_index = i
            break

    if first_ref_index is None:
        raise RuntimeError("Reference list start not found.")

    bookmark_id = 1000
    for p in paragraphs[first_ref_index:]:
        text = paragraph_text(p).strip()
        match = REF_ENTRY_RE.match(text)
        if not match:
            continue
        ref_num = match.group(1)
        if add_reference_bookmark(p, ref_num, bookmark_id):
            bookmark_id += 1

    for p in paragraphs[:first_ref_index]:
        text = paragraph_text(p)
        if CITATION_RE.search(text):
            rebuild_paragraph_with_links(p, text)

    return ET.tostring(root, encoding="utf-8", xml_declaration=True)


def fix_docx(input_path: Path, output_path: Path):
    with zipfile.ZipFile(input_path, "r") as zin:
        with zipfile.ZipFile(output_path, "w", compression=zipfile.ZIP_DEFLATED) as zout:
            for item in zin.infolist():
                data = zin.read(item.filename)
                if item.filename == "word/document.xml":
                    data = process_document_xml(data)
                zout.writestr(item, data)


def main():
    if len(sys.argv) != 3:
        raise SystemExit("Usage: fix_reference_links_xml.py <input.docx> <output.docx>")

    input_path = Path(sys.argv[1])
    output_path = Path(sys.argv[2])
    fix_docx(input_path, output_path)
    print(output_path)


if __name__ == "__main__":
    main()
