import argparse
import copy
import hashlib
import json
import zipfile
from pathlib import Path

from lxml import etree


W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
XML_NS = "http://www.w3.org/XML/1998/namespace"
NS = {"w": W_NS}


def w_tag(local: str) -> str:
    return f"{{{W_NS}}}{local}"


def paragraph_text(paragraph) -> str:
    return "".join(paragraph.xpath(".//w:t/text()", namespaces=NS))


def find_paragraph(root, exact_text: str):
    matches = [p for p in root.xpath(".//w:p", namespaces=NS) if paragraph_text(p) == exact_text]
    if len(matches) != 1:
        raise RuntimeError(f"Expected one paragraph for {exact_text!r}, found {len(matches)}")
    return matches[0]


def clean_run_properties(run_properties, color: str = "000000"):
    rpr = copy.deepcopy(run_properties) if run_properties is not None else etree.Element(w_tag("rPr"))
    for element in rpr.findall("w:color", NS):
        rpr.remove(element)
    color_element = etree.SubElement(rpr, w_tag("color"))
    color_element.set(w_tag("val"), color)
    for local in ("b", "bCs", "i", "iCs"):
        for element in rpr.findall(f"w:{local}", NS):
            rpr.remove(element)
    return rpr


def add_text_run(paragraph, text: str, run_properties):
    run = etree.SubElement(paragraph, w_tag("r"))
    run.append(clean_run_properties(run_properties))
    text_element = etree.SubElement(run, w_tag("t"))
    if text.startswith(" ") or text.endswith(" "):
        text_element.set(f"{{{XML_NS}}}space", "preserve")
    text_element.text = text


def replace_with_paragraphs(root, placeholder_text: str, new_paragraphs):
    placeholder = find_paragraph(root, placeholder_text)
    parent = placeholder.getparent()
    insert_at = parent.index(placeholder)
    ppr = placeholder.find("w:pPr", NS)
    first_run = placeholder.find(".//w:r", NS)
    run_properties = first_run.find("w:rPr", NS) if first_run is not None else None

    paragraph_template = etree.Element(w_tag("p"), nsmap=placeholder.nsmap)
    if ppr is not None:
        body_ppr = copy.deepcopy(ppr)
        for keep_next in body_ppr.findall("w:keepNext", NS):
            body_ppr.remove(keep_next)
        paragraph_template.append(body_ppr)

    parent.remove(placeholder)
    for offset, text in enumerate(new_paragraphs):
        paragraph = copy.deepcopy(paragraph_template)
        add_text_run(paragraph, text, run_properties)
        parent.insert(insert_at + offset, paragraph)


def replace_cover_name(root, old_text: str, new_text: str):
    paragraph = find_paragraph(root, old_text)
    ppr = paragraph.find("w:pPr", NS)
    first_run = paragraph.find(".//w:r", NS)
    run_properties = first_run.find("w:rPr", NS) if first_run is not None else None
    for child in list(paragraph):
        if child is not ppr:
            paragraph.remove(child)
    run = etree.SubElement(paragraph, w_tag("r"))
    rpr = copy.deepcopy(run_properties) if run_properties is not None else etree.Element(w_tag("rPr"))
    for color in rpr.findall("w:color", NS):
        rpr.remove(color)
    color = etree.SubElement(rpr, w_tag("color"))
    color.set(w_tag("val"), "000000")
    run.append(rpr)
    text_element = etree.SubElement(run, w_tag("t"))
    text_element.text = new_text


def keep_headings_with_content(root):
    prefixes = tuple(f"1.{number}." for number in range(1, 9))
    for paragraph in root.xpath(".//w:p", namespaces=NS):
        if not paragraph_text(paragraph).startswith(prefixes):
            continue
        ppr = paragraph.find("w:pPr", NS)
        if ppr is None:
            ppr = etree.Element(w_tag("pPr"))
            paragraph.insert(0, ppr)
        if ppr.find("w:keepNext", NS) is None:
            ppr.append(etree.Element(w_tag("keepNext")))


def start_chapters_on_new_page(root):
    chapter_titles = {"CAPÍTULO 2", "CAPÍTULO 3"}
    for paragraph in root.xpath(".//w:body/w:p", namespaces=NS):
        if paragraph_text(paragraph) not in chapter_titles:
            continue
        ppr = paragraph.find("w:pPr", NS)
        if ppr is None:
            ppr = etree.Element(w_tag("pPr"))
            paragraph.insert(0, ppr)
        if ppr.find("w:pageBreakBefore", NS) is None:
            ppr.append(etree.Element(w_tag("pageBreakBefore")))
        if ppr.find("w:keepNext", NS) is None:
            ppr.append(etree.Element(w_tag("keepNext")))


def update_manual_index(root):
    pages = {
        "1.1.": "4",
        "1.2.": "5",
        "1.3.": "7",
        "1.4.": "8",
        "1.5.": "9",
        "1.6.": "10",
        "1.7.": "12",
        "1.8.": "13",
        "2.1.": "15",
        "2.2.": "15",
        "2.3.": "15",
        "2.4.": "15",
        "2.5.": "15",
        "2.6.": "15",
        "2.7": "15",
        "3.1.": "17",
        "3.2.": "17",
    }
    index_paragraphs = root.xpath(".//w:body//w:p", namespaces=NS)
    inside_index = False
    for paragraph in index_paragraphs:
        text = paragraph_text(paragraph)
        if text == "ÍNDICE":
            inside_index = True
            continue
        if text == "INTRODUCCIÓN":
            break
        if not inside_index:
            continue
        if not paragraph.xpath(".//w:tab", namespaces=NS):
            continue
        prefix = next((item for item in pages if text.startswith(item)), None)
        if prefix is None:
            continue
        elements = list(paragraph.iter())
        last_tab_index = max(index for index, item in enumerate(elements) if item.tag == w_tag("tab"))
        page_nodes = [item for item in elements[last_tab_index + 1 :] if item.tag == w_tag("t")]
        if not page_nodes:
            raise RuntimeError(f"No page number found in index entry: {text}")
        page_nodes[0].text = pages[prefix]
        for extra_node in page_nodes[1:]:
            extra_node.text = ""


def write_docx(reference: Path, output: Path, replacement_parts):
    output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(reference, "r") as source, zipfile.ZipFile(output, "w") as target:
        for info in source.infolist():
            data = replacement_parts.get(info.filename, source.read(info.filename))
            target.writestr(info, data)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("reference_docx")
    parser.add_argument("content_json")
    parser.add_argument("output_docx")
    parser.add_argument("--expected-sha256", required=True)
    args = parser.parse_args()

    reference = Path(args.reference_docx)
    content_path = Path(args.content_json)
    output = Path(args.output_docx)

    actual_hash = hashlib.sha256(reference.read_bytes()).hexdigest()
    if actual_hash.lower() != args.expected_sha256.lower():
        raise RuntimeError(f"Reference hash mismatch: {actual_hash}")

    content = json.loads(content_path.read_text(encoding="utf-8"))
    placeholders = {
        "1.1": "[En este acápite el estudiante debe describir el sistema que será desarrollado o implementado, indicando su propósito, módulos principales, usuarios involucrados y problema que resuelve dentro de la organización. Debe evidenciar la relación directa con los requerimientos definidos en EFSRT III.]",
        "1.2": "[El estudiante debe detallar las herramientas utilizadas para el desarrollo del sistema, tales como lenguaje de programación, framework, gestor de base de datos, IDE, librerías y dependencias. Debe explicar el proceso de instalación, configuración y preparación del entorno de trabajo.]",
        "1.3": "[En este apartado se debe describir la estructura del proyecto (carpetas, capas, módulos, arquitectura aplicada) y el uso de herramientas de control de versiones como Git. Se debe evidenciar la gestión de repositorios, ramas y control de cambios.]",
        "1.4": "[El estudiante debe explicar el desarrollo de la lógica de negocio del sistema, incluyendo controladores, servicios, modelos, acceso a base de datos y APIs. Debe evidenciar la implementación de funcionalidades definidas en los requisitos.]",
        "1.5": "[En este acápite se debe describir la construcción de la interfaz de usuario, incluyendo vistas, componentes, formularios y navegación. Debe demostrar coherencia con el diseño UX previamente planteado.]",
        "1.6": "[El estudiante debe explicar cómo se integraron los distintos módulos del sistema (frontend, backend y base de datos), evidenciando la comunicación entre componentes y el funcionamiento completo del sistema.]",
        "1.7": "[En este apartado se debe describir cómo se implementaron mecanismos de validación de datos en formularios y servicios, así como el manejo adecuado de excepciones y mensajes de error para evitar fallas del sistema.]",
        "1.8": "[El estudiante debe explicar los mecanismos de seguridad aplicados, tales como autenticación de usuarios, autorización por roles, cifrado de contraseñas y protección contra accesos no autorizados. Debe evidenciar buenas prácticas de seguridad.]"
    }

    with zipfile.ZipFile(reference, "r") as archive:
        document_xml = archive.read("word/document.xml")
    root = etree.fromstring(document_xml)

    replace_cover_name(root, "(NOMBRE DEL SISTEMA ELEGIDO)", content["system_name"])
    update_manual_index(root)
    for section, placeholder in placeholders.items():
        replace_with_paragraphs(root, placeholder, content["sections"][section])
    keep_headings_with_content(root)
    start_chapters_on_new_page(root)

    patched_xml = etree.tostring(root, xml_declaration=True, encoding="UTF-8", standalone="yes")
    write_docx(reference, output, {"word/document.xml": patched_xml})
    print(output.resolve())


if __name__ == "__main__":
    main()
