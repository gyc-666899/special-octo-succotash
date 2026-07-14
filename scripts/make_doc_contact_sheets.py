from pathlib import Path
from PIL import Image, ImageDraw, ImageFont

root = Path(__file__).resolve().parents[1] / "docs" / "generated" / "_render"
font_path = "C:/Windows/Fonts/msyh.ttc"
font = ImageFont.truetype(font_path, 18)
for folder in [p for p in root.iterdir() if p.is_dir()]:
    pages = sorted(folder.glob("page-*.png"))
    if not pages:
        continue
    thumbs = []
    for page in pages:
        img = Image.open(page).convert("RGB")
        img.thumbnail((360, 470))
        thumbs.append((page.name, img.copy()))
    cols = 3
    rows = (len(thumbs) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * 390, rows * 520), "#d9dde3")
    draw = ImageDraw.Draw(sheet)
    for index, (name, img) in enumerate(thumbs):
        x = (index % cols) * 390 + 15
        y = (index // cols) * 520 + 35
        sheet.paste(img, (x, y))
        draw.text((x, 8 + (index // cols) * 520), name, font=font, fill="#111111")
    sheet.save(folder / "contact-sheet.png")
    print(folder / "contact-sheet.png")
