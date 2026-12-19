"""Export the path-only campus artwork to Android, or check it with --check."""
from pathlib import Path
import sys
from xml.etree import ElementTree as ET

project = Path(__file__).resolve().parents[1]
art = project.parent / 'preview' / 'landmarks'
res = project / 'app' / 'src' / 'main' / 'res'
accent = ET.parse(res / 'values' / 'colors.xml').find("color[@name='accent']").text


def vector(svg):
    source = ET.parse(svg).getroot()
    w, h = source.attrib['width'], source.attrib['height']
    assert source.get('viewBox') == f'0 0 {w} {h}' and source.get('stroke') == accent
    lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        f'<!-- Generated from {svg.name} by checks/landmark_vectors.py -->',
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"',
        f'    android:width="{w}dp" android:height="{h}dp"',
        f'    android:viewportWidth="{w}" android:viewportHeight="{h}">',
    ]
    for path in source.findall('{http://www.w3.org/2000/svg}path'):
        # At track size, a secondary line less than one pixel away blurs the facade.
        if path.get('data-detail') == 'fine':
            continue
        if path.get('stroke') == 'none':
            assert path.get('fill') == accent
            lines.append('    <path android:fillColor="@color/accent"')
        else:
            width = max(2.2, float(path.get('stroke-width', source.get('stroke-width'))))
            lines.append(f'    <path android:strokeColor="@color/accent" android:strokeWidth="{width}"')
            lines.append('        android:strokeLineCap="round" android:strokeLineJoin="round"')
        lines.append(f'        android:pathData="{path.attrib["d"]}" />')
    return '\n'.join(lines + ['</vector>', ''])


for name in ('preparatory_school', 'south_gate', 'youlan_hall', 'auditorium'):
    output = res / 'drawable' / f'campus_{name}.xml'
    contents = vector(art / f'{name}.svg')
    if '--check' in sys.argv:
        if output.read_text(encoding='utf-8') != contents:
            raise SystemExit(f'Outdated vector: {output}')
    else:
        output.write_text(contents, encoding='utf-8')
    print(output.name)
