#!/usr/bin/env python3
"""초간단 2048 런처 아이콘·스토어 아이콘 생성 (PIL).

아이콘 원본: downloads/game-2048-icons/01-blue-2048-tiles.png
(파란 3D 2·4·8·2048 타일 — 사용자가 고른 1번 시안)
"""
import os
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app", "src", "main", "res")
OUT_STORE = "/workspace/downloads/game-2048-store-v1.0.0"
SRC = "/workspace/downloads/game-2048-icons/01-blue-2048-tiles.png"
PREVIEW_DIR = "/workspace/tmp/game-2048-icon-preview"

# 원본에서 파란 라운드 사각형 타일 보드가 차지하는 영역(1024 기준 실측 204..819)
ART_BOX = (204, 204, 820, 820)
ADAPTIVE_ART_DP = 78.0
ADAPTIVE_CANVAS_DP = 108.0

BG_START = "#F8FAFC"
BG_END = "#E6EDF5"
BG_START_RGB = (248, 250, 252)
BG_END_RGB = (230, 237, 245)


def load_src():
    return Image.open(SRC).convert("RGB")


def rounded_mask(size, radius_frac=0.223, kind="rounded"):
    s4 = size * 4
    m = Image.new("L", (s4, s4), 0)
    d = ImageDraw.Draw(m)
    if kind == "circle":
        d.ellipse([0, 0, s4 - 1, s4 - 1], fill=255)
    else:
        d.rounded_rectangle([0, 0, s4 - 1, s4 - 1], radius=int(s4 * radius_frac), fill=255)
    return m.resize((size, size), Image.LANCZOS)


def art_rgba(size):
    """파란 라운드 사각형 타일 보드만 남긴 RGBA(모서리는 투명)."""
    src = load_src().crop(ART_BOX).resize((size, size), Image.LANCZOS).convert("RGBA")
    mask = rounded_mask(size, radius_frac=0.27)
    # 안쪽은 원본 그대로, 모서리 바깥만 투명
    src.putalpha(mask)
    return src


def make_full_icon(src, size, kind="rounded"):
    """원본 전체(연한 바탕 + 파란 타일 보드)를 라운드/원형으로 자른다."""
    img = src.resize((size, size), Image.LANCZOS).convert("RGBA")
    img.putalpha(rounded_mask(size, kind=kind))
    return img


def make_foreground(canvas_px):
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    art = art_rgba(art_px)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(art, (off, off))
    return out


def make_monochrome(canvas_px):
    art_px = int(round(canvas_px * ADAPTIVE_ART_DP / ADAPTIVE_CANVAS_DP))
    alpha = rounded_mask(art_px, radius_frac=0.27)
    glyph = Image.new("RGBA", (art_px, art_px), (255, 255, 255, 255))
    glyph.putalpha(alpha)
    out = Image.new("RGBA", (canvas_px, canvas_px), (0, 0, 0, 0))
    off = (canvas_px - art_px) // 2
    out.alpha_composite(glyph, (off, off))
    return out


def bg_gradient(size):
    c0 = np.array(BG_START_RGB, dtype=np.float32)
    c1 = np.array(BG_END_RGB, dtype=np.float32)
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    t = (xx + yy) / (2.0 * (size - 1))
    arr = c0 + (c1 - c0) * t[..., None]
    return Image.fromarray(arr.clip(0, 255).astype(np.uint8), "RGB").convert("RGBA")


def write_adaptive_xml():
    xml = """<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
    <monochrome android:drawable="@mipmap/ic_launcher_monochrome" />
</adaptive-icon>
"""
    d = os.path.join(RES, "mipmap-anydpi-v26")
    os.makedirs(d, exist_ok=True)
    for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
        with open(os.path.join(d, name), "w", encoding="utf-8") as f:
            f.write(xml)

    bg = f"""<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- 연한 하늘빛 그라디언트 바탕 -->
    <path android:pathData="M0,0h108v108h-108z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0"
                android:startY="0"
                android:endX="108"
                android:endY="108"
                android:startColor="{BG_START}"
                android:endColor="{BG_END}" />
        </aapt:attr>
    </path>
</vector>
"""
    dd = os.path.join(RES, "drawable")
    os.makedirs(dd, exist_ok=True)
    with open(os.path.join(dd, "ic_launcher_background.xml"), "w", encoding="utf-8") as f:
        f.write(bg)


def main():
    src = load_src()
    densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
    for name, scale in densities.items():
        folder = os.path.join(RES, f"mipmap-{name}")
        os.makedirs(folder, exist_ok=True)
        legacy_size = int(round(48 * scale))
        fg_size = int(round(ADAPTIVE_CANVAS_DP * scale))
        make_full_icon(src, legacy_size, "rounded").save(os.path.join(folder, "ic_launcher.png"), optimize=True)
        make_full_icon(src, legacy_size, "circle").save(os.path.join(folder, "ic_launcher_round.png"), optimize=True)
        make_foreground(fg_size).save(os.path.join(folder, "ic_launcher_foreground.png"), optimize=True)
        make_monochrome(fg_size).save(os.path.join(folder, "ic_launcher_monochrome.png"), optimize=True)

    write_adaptive_xml()

    # Play 스토어 512 아이콘 — 원본 정사각(RGB, 투명 없음)
    os.makedirs(OUT_STORE, exist_ok=True)
    icon512 = src.resize((512, 512), Image.LANCZOS).convert("RGB")
    icon512.save(os.path.join(OUT_STORE, "icon-512.png"), optimize=True)
    docs_icon = os.path.join(ROOT, "docs", "icon-512.png")
    if os.path.isdir(os.path.dirname(docs_icon)):
        icon512.save(docs_icon, optimize=True)

    # 미리보기(적응형 원형·라운드·모노크롬)
    os.makedirs(PREVIEW_DIR, exist_ok=True)
    fg432 = make_foreground(432)
    mono432 = make_monochrome(432)
    bg432 = bg_gradient(432)
    comp = Image.alpha_composite(bg432, fg432)
    for kind in ("circle", "rounded"):
        m = rounded_mask(432, kind=kind)
        out = Image.new("RGBA", (432, 432), (242, 244, 246, 255))
        out.paste(comp, (0, 0), m)
        out.save(os.path.join(PREVIEW_DIR, f"preview_{kind}.png"))
    out = Image.new("RGBA", (432, 432), (24, 24, 28, 255))
    tint = Image.new("RGBA", (432, 432), (214, 232, 255, 255))
    tint.putalpha(mono432.split()[3])
    Image.alpha_composite(out, tint).save(os.path.join(PREVIEW_DIR, "preview_monochrome.png"))
    print("icons done")


if __name__ == "__main__":
    main()
