"""Convertit des icônes Tabler (SVG « outline », uniquement des <path>) en VectorDrawable Android.

Usage : python -I tools/design/svg_to_vector.py <dossier_svg> <dossier_res_drawable> nom1 nom2 ...
Les icônes sont tracées en blanc ; la couleur est appliquée par le code (tint).
Source : https://github.com/tabler/tabler-icons — licence MIT (voir android/third_party/Tabler-LICENSE.txt).
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

NS = "{http://www.w3.org/2000/svg}"


def convert(svg_file: Path) -> str:
    root = ET.fromstring(re.sub(r"<!--.*?-->", "", svg_file.read_text(encoding="utf-8"), flags=re.S))
    paths = []
    for el in root.iter():
        tag = el.tag.replace(NS, "")
        if tag == "svg":
            continue
        if tag != "path":
            raise ValueError(f"{svg_file.name}: élément <{tag}> non géré")
        d = el.attrib["d"]
        if el.attrib.get("stroke") == "none":  # chemin invisible de Tabler
            continue
        paths.append(d)
    body = "\n".join(
        f'    <path android:pathData="{d}" android:strokeColor="#FFFFFFFF" android:strokeWidth="2" '
        f'android:strokeLineCap="round" android:strokeLineJoin="round" android:fillColor="#00000000"/>'
        for d in paths
    )
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        f"<!-- Tabler Icons « {svg_file.stem} » (MIT, © Paweł Kuna), converti par tools/design/svg_to_vector.py -->\n"
        '<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" '
        'android:viewportWidth="24" android:viewportHeight="24">\n' + body + "\n</vector>\n"
    )


def main():
    src, dst, names = Path(sys.argv[1]), Path(sys.argv[2]), sys.argv[3:]
    for n in names:
        out = dst / ("tb_" + n.replace("-", "_") + ".xml")
        out.write_text(convert(src / f"{n}.svg"), encoding="utf-8")
        print(out)


if __name__ == "__main__":
    main()
