#!/usr/bin/env python3
"""make-static-fonts.py — as fontes da app em instâncias estáticas, uma por peso.

As três famílias do design (Space Grotesk, Geist, JetBrains Mono) são **variáveis** e vivem em
`design/fontes/`. A app não as usa assim: no Compose (BOM 2024.10.01) um `Font(R.font.x,
variationSettings = …)` não aplicava o eixo de peso — saía sempre a instância por omissão do
ficheiro (300 no Space Grotesk, 400 nas outras) e o «negrito» que se via era sintético. Medido no
S10+ em 2026-12-18: o título «Ajustes» (600) desenhava-se em Light.

Este script corta cada família nos pesos que o tema usa e escreve `res/font/<familia>_<peso>.ttf`.
Precisa do fontTools (`pip install fonttools`, num venv).

    .work/venv-fontes/bin/python tools/make-static-fonts.py
"""
import pathlib
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

RAIZ = pathlib.Path(__file__).resolve().parent.parent
ORIGEM = RAIZ / "design/fontes"
DESTINO = RAIZ / "app/app/src/main/res/font"
FAMILIAS = ("space_grotesk", "geist", "jetbrains_mono")
PESOS = (400, 500, 600, 700)

for familia in FAMILIAS:
    for peso in PESOS:
        fonte = TTFont(ORIGEM / f"{familia}.ttf")
        eixo = next(a for a in fonte["fvar"].axes if a.axisTag == "wght")
        alvo = min(max(peso, eixo.minValue), eixo.maxValue)
        estatica = instancer.instantiateVariableFont(fonte, {"wght": alvo}, updateFontNames=False)
        estatica["OS/2"].usWeightClass = peso
        saida = DESTINO / f"{familia}_{peso}.ttf"
        estatica.save(saida)
        print(f"{saida.relative_to(RAIZ)}  ({saida.stat().st_size // 1024} KB)")
