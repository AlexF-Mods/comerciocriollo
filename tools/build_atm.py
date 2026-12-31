#!/usr/bin/env python3
"""Dibuja las texturas y escribe los modelos del cajero automático. Solo biblioteca estándar.

    python3 tools/build_atm.py
"""
import json
import struct
import zlib
from pathlib import Path

ASSETS = Path(__file__).resolve().parent.parent / "src/main/resources/assets/comerciocriollo"
BLUE, BLUE_LIGHT, BLUE_DARK = (39, 69, 124), (62, 98, 164), (24, 42, 82)
YELLOW, YELLOW_DARK = (245, 194, 27), (196, 146, 14)
GREY, GREY_LIGHT, GREY_DARK = (150, 158, 170), (196, 203, 212), (92, 99, 112)
BLACK, GREEN, GREEN_DARK = (22, 24, 30), (125, 240, 176), (13, 43, 34)
WHITE, RED = (240, 242, 245), (205, 52, 46)


class Canvas:
    def __init__(self, size=16, fill=(0, 0, 0, 0)):
        self.size = size
        self.px = [[fill] * size for _ in range(size)]

    def rect(self, x0, y0, x1, y1, color):
        """Rellena de (x0, y0) a (x1, y1), ambos incluidos."""
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.px[y][x] = (*color, 255)

    def dots(self, points, color):
        for x, y in points:
            self.px[y][x] = (*color, 255)

    def save(self, name):
        raw = b"".join(b"\0" + bytes(v for p in row for v in p) for row in self.px)
        data = b"\x89PNG\r\n\x1a\n"
        for kind, body in ((b"IHDR", struct.pack(">IIBBBBB", self.size, self.size, 8, 6, 0, 0, 0)),
                           (b"IDAT", zlib.compress(raw, 9)), (b"IEND", b"")):
            data += struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
        path = ASSETS / "textures" / f"{name}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)


def panel(canvas):
    canvas.rect(0, 0, 15, 15, BLUE)
    canvas.rect(0, 0, 15, 0, BLUE_LIGHT)
    canvas.rect(0, 0, 0, 15, BLUE_LIGHT)
    canvas.rect(15, 0, 15, 15, BLUE_DARK)
    canvas.rect(0, 15, 15, 15, BLUE_DARK)


def textures():
    side = Canvas()
    panel(side)
    side.rect(1, 5, 14, 6, YELLOW)
    side.rect(1, 6, 14, 6, YELLOW_DARK)
    side.save("block/cajero_lado")

    front = Canvas()  # mitad de abajo: ranura de billetes y puerta
    panel(front)
    front.rect(3, 1, 12, 4, GREY)
    front.rect(3, 1, 12, 1, GREY_LIGHT)
    front.rect(3, 4, 12, 4, GREY_DARK)
    front.rect(4, 2, 11, 3, BLACK)
    front.rect(5, 3, 10, 3, (120, 190, 110))
    front.rect(1, 6, 14, 6, YELLOW)
    front.rect(3, 8, 12, 13, BLUE_LIGHT)
    front.rect(4, 9, 12, 13, BLUE_DARK)
    front.rect(4, 9, 11, 12, BLUE)
    front.dots([(10, 10), (10, 11)], GREY_LIGHT)
    front.save("block/cajero_frente")

    screen = Canvas()  # pantalla con saldo y botones laterales
    screen.rect(0, 0, 15, 15, GREY_DARK)
    screen.rect(1, 1, 14, 9, BLACK)
    screen.rect(2, 2, 13, 8, GREEN_DARK)
    screen.rect(3, 3, 8, 3, GREEN)
    screen.rect(3, 5, 11, 5, GREEN)
    screen.rect(3, 7, 6, 7, GREEN)
    screen.rect(10, 7, 12, 7, YELLOW)
    screen.dots([(0, 3), (0, 5), (0, 7), (15, 3), (15, 5), (15, 7)], GREY_LIGHT)
    screen.save("block/cajero_pantalla")

    keys = Canvas()  # bandeja: teclado, ranura de tarjeta y teclas de color
    keys.rect(0, 0, 15, 15, GREY)
    keys.rect(0, 0, 15, 0, GREY_LIGHT)
    for row in range(3):
        for column in range(3):
            keys.dots([(4 + column * 2, 1 + row * 2)], WHITE)
            keys.dots([(4 + column * 2, 2 + row * 2)], GREY_DARK)
    keys.dots([(10, 1)], RED)
    keys.dots([(10, 3)], YELLOW)
    keys.dots([(10, 5)], (70, 170, 90))
    keys.rect(12, 2, 13, 2, BLACK)
    keys.dots([(12, 1), (13, 1)], GREEN)
    keys.save("block/cajero_teclado")

    sign = Canvas()  # letrero: moneda y $
    sign.rect(0, 0, 15, 15, YELLOW)
    sign.rect(0, 0, 15, 0, (255, 224, 110))
    sign.rect(0, 4, 15, 4, YELLOW_DARK)
    for x, glyph in ((1, ("111", "101", "111", "101")), (5, ("111", "010", "010", "010")), (9, ("10001", "11011", "10101", "10001"))):
        for y, line in enumerate(glyph):
            sign.dots([(x + i, y) for i, bit in enumerate(line) if bit == "1"], BLUE_DARK)
    sign.save("block/cajero_letrero")

    icon = Canvas()
    icon.rect(3, 0, 12, 15, BLUE_DARK)
    icon.rect(4, 1, 11, 3, YELLOW)
    icon.dots([(5, 2), (7, 2), (8, 2), (10, 2)], BLUE_DARK)
    icon.rect(4, 4, 11, 8, GREY)
    icon.rect(5, 4, 10, 7, GREEN_DARK)
    icon.dots([(6, 5), (7, 5), (8, 5), (6, 6)], GREEN)
    icon.rect(4, 9, 11, 9, GREY_LIGHT)
    icon.dots([(5, 9), (7, 9), (9, 9)], GREY_DARK)
    icon.rect(4, 10, 11, 14, BLUE)
    icon.rect(4, 10, 4, 14, BLUE_LIGHT)
    icon.rect(6, 11, 9, 11, BLACK)
    icon.rect(6, 12, 9, 12, (120, 190, 110))
    icon.save("item/cajero_automatico")


def box(start, end, north, up=None, cull=()):
    """Caja con ``north`` al frente y el azul del costado en lo demás; las caras usan la misma escala 1:1."""
    x0, y0, z0 = start
    x1, y1, z1 = end
    faces = {
        "north": {"uv": [0, 0, 16, 16] if north != "#side" else [16 - x1, 16 - y1, 16 - x0, 16 - y0], "texture": north},
        "south": {"uv": [x0, 16 - y1, x1, 16 - y0], "texture": "#side"},
        "east": {"uv": [16 - z1, 16 - y1, 16 - z0, 16 - y0], "texture": "#side"},
        "west": {"uv": [z0, 16 - y1, z1, 16 - y0], "texture": "#side"},
        "up": {"uv": [x0, 8, x1, 15], "texture": "#side"},
        "down": {"uv": [x0, 8, x1, 15], "texture": "#side"},
    }
    if up:
        faces["up"] = up
    for side in cull:
        faces.pop(side)
    return {"from": list(start), "to": list(end), "faces": faces}


def models():
    textures_used = {
        "side": "comerciocriollo:block/cajero_lado", "front": "comerciocriollo:block/cajero_frente",
        "screen": "comerciocriollo:block/cajero_pantalla", "keys": "comerciocriollo:block/cajero_teclado",
        "sign": "comerciocriollo:block/cajero_letrero", "particle": "comerciocriollo:block/cajero_lado"}
    lower = [box((1, 0, 4), (15, 14, 16), "#front"),
             box((1, 14, 7), (15, 16, 16), "#side", cull=("up", "down")),
             box((2, 14, 3), (14, 14.5, 7), "#side", up={"uv": [1, 0, 15, 7], "texture": "#keys"})]
    screen = box((2, 0, 7), (14, 10, 16), "#screen", cull=("up", "down"))
    screen["faces"]["north"]["uv"] = [0, 0, 16, 10]
    screen["light_emission"] = 8
    sign = box((1, 10, 4), (15, 15, 16), "#sign")
    sign["faces"]["north"]["uv"] = [0, 0, 16, 5]
    sign["light_emission"] = 8
    upper = [screen, sign,
             box((1, 0, 4), (2, 10, 16), "#side", cull=("up", "down")),
             box((14, 0, 4), (15, 10, 16), "#side", cull=("up", "down"))]
    folder = ASSETS / "models"
    for name, elements in (("lower", lower), ("upper", upper)):
        write(folder / f"block/cajero_automatico_{name}.json",
              {"parent": "minecraft:block/block", "textures": textures_used, "elements": elements})
    write(folder / "item/cajero_automatico.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": "comerciocriollo:item/cajero_automatico"}})


def write(path, value):
    path.write_text(json.dumps(value, indent=2) + "\n")


if __name__ == "__main__":
    textures()
    models()
