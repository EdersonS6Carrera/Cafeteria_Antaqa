import argparse
import hashlib
import json
import zipfile
from pathlib import Path

from lxml import etree


W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
NS = {"w": W_NS}


def qn(name: str) -> str:
    prefix, local = name.split(":", 1)
    if prefix != "w":
        raise ValueError(name)
    return f"{{{W_NS}}}{local}"


def attr(element, name):
    return element.get(qn(name)) if element is not None else None


def paragraph_record(tree, paragraph, part, index):
    texts = paragraph.xpath(".//w:t/text()", namespaces=NS)
    deleted = paragraph.xpath(".//w:delText/text()", namespaces=NS)
    ppr = paragraph.find("w:pPr", NS)
    pstyle = ppr.find("w:pStyle", NS) if ppr is not None else None
    numpr = ppr.find("w:numPr", NS) if ppr is not None else None
    ilvl = numpr.find("w:ilvl", NS) if numpr is not None else None
    numid = numpr.find("w:numId", NS) if numpr is not None else None
    jc = ppr.find("w:jc", NS) if ppr is not None else None
    spacing = ppr.find("w:spacing", NS) if ppr is not None else None
    ind = ppr.find("w:ind", NS) if ppr is not None else None
    runs = []
    for run_index, run in enumerate(paragraph.xpath("./w:r", namespaces=NS), start=1):
        rpr = run.find("w:rPr", NS)
        fonts = rpr.find("w:rFonts", NS) if rpr is not None else None
        size = rpr.find("w:sz", NS) if rpr is not None else None
        color = rpr.find("w:color", NS) if rpr is not None else None
        runs.append(
            {
                "index": run_index,
                "text": "".join(run.xpath(".//w:t/text()", namespaces=NS)),
                "bold": rpr.find("w:b", NS) is not None if rpr is not None else False,
                "italic": rpr.find("w:i", NS) is not None if rpr is not None else False,
                "font": attr(fonts, "w:ascii"),
                "size_half_points": attr(size, "w:val"),
                "color": attr(color, "w:val"),
            }
        )
    return {
        "part": part,
        "index": index,
        "path": tree.getpath(paragraph),
        "text": "".join(texts),
        "deleted_text": "".join(deleted),
        "style": attr(pstyle, "w:val"),
        "numbering": {
            "level": attr(ilvl, "w:val"),
            "num_id": attr(numid, "w:val"),
        },
        "alignment": attr(jc, "w:val"),
        "spacing": {
            "before": attr(spacing, "w:before"),
            "after": attr(spacing, "w:after"),
            "line": attr(spacing, "w:line"),
            "line_rule": attr(spacing, "w:lineRule"),
        },
        "indent": {
            "left": attr(ind, "w:left"),
            "right": attr(ind, "w:right"),
            "first_line": attr(ind, "w:firstLine"),
            "hanging": attr(ind, "w:hanging"),
        },
        "page_break_before": ppr.find("w:pageBreakBefore", NS) is not None if ppr is not None else False,
        "keep_next": ppr.find("w:keepNext", NS) is not None if ppr is not None else False,
        "runs": runs,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("input_docx")
    parser.add_argument("output_json")
    args = parser.parse_args()

    input_path = Path(args.input_docx)
    package_hash = hashlib.sha256(input_path.read_bytes()).hexdigest()
    report = {
        "reference": str(input_path.resolve()),
        "sha256": package_hash,
        "size": input_path.stat().st_size,
        "parts": [],
        "paragraphs": [],
        "tables": [],
    }

    with zipfile.ZipFile(input_path) as archive:
        for info in archive.infolist():
            data = archive.read(info.filename)
            report["parts"].append(
                {
                    "path": info.filename,
                    "size": len(data),
                    "sha256": hashlib.sha256(data).hexdigest(),
                }
            )

        xml_parts = [
            name
            for name in archive.namelist()
            if name == "word/document.xml"
            or name.startswith("word/header") and name.endswith(".xml")
            or name.startswith("word/footer") and name.endswith(".xml")
        ]
        for part in xml_parts:
            root = etree.fromstring(archive.read(part))
            tree = root.getroottree()
            for index, paragraph in enumerate(root.xpath(".//w:p", namespaces=NS), start=1):
                report["paragraphs"].append(paragraph_record(tree, paragraph, part, index))

            for index, table in enumerate(root.xpath(".//w:tbl", namespaces=NS), start=1):
                rows = []
                for row in table.xpath("./w:tr", namespaces=NS):
                    cells = []
                    for cell in row.xpath("./w:tc", namespaces=NS):
                        cells.append("\n".join(cell.xpath(".//w:p//w:t/text()", namespaces=NS)))
                    rows.append(cells)
                report["tables"].append(
                    {
                        "part": part,
                        "index": index,
                        "path": tree.getpath(table),
                        "rows": rows,
                    }
                )

    output_path = Path(args.output_json)
    output_path.parent.mkdir(parents=True, exist_ok=True)
    output_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")


if __name__ == "__main__":
    main()
