"""
Script to update the MIVAL app logo with the new logo-mivap.png
Generates all required mipmap sizes and drawable resources.
"""

from PIL import Image, ImageDraw
import os
import shutil

SOURCE = r"C:\Users\jeanm\OneDrive\Images\logo-mivap.png"
RES_DIR = r"C:\Users\jeanm\StudioProjects\mival\app\src\main\res"

# Android mipmap sizes for launcher icons
MIPMAP_SIZES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

# Foreground layer is larger (108dp * density)
FOREGROUND_SIZES = {
    "mipmap-mdpi": 108,
    "mipmap-hdpi": 162,
    "mipmap-xhdpi": 216,
    "mipmap-xxhdpi": 324,
    "mipmap-xxxhdpi": 432,
}


def make_square(img):
    """Make image square by adding transparent padding."""
    w, h = img.size
    size = max(w, h)
    new_img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    offset = ((size - w) // 2, (size - h) // 2)
    new_img.paste(img, offset)
    return new_img


def make_round(img):
    """Apply circular mask to make a round icon."""
    size = img.size[0]
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    draw.ellipse((0, 0, size, size), fill=255)
    result = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    result.paste(img, mask=mask)
    return result


def make_foreground(img, target_size):
    """Create foreground layer with logo centered in the safe zone (66% of total)."""
    canvas = Image.new("RGBA", (target_size, target_size), (0, 0, 0, 0))
    # Safe zone is ~66% of the total area
    logo_size = int(target_size * 0.66)
    resized = img.resize((logo_size, logo_size), Image.LANCZOS)
    offset = (target_size - logo_size) // 2
    canvas.paste(resized, (offset, offset), resized)
    return canvas


def make_monochrome(img):
    """Create a monochrome (white silhouette) version for themed icons."""
    grayscale = img.convert("LA")
    # Create white version with alpha from original
    w, h = img.size
    mono = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    for x in range(w):
        for y in range(h):
            _, a = grayscale.getpixel((x, y))
            if a > 30:  # threshold
                mono.putpixel((x, y), (255, 255, 255, a))
    return mono


def save_webp(img, path):
    """Save image as WebP."""
    # Convert RGBA to RGB with white background for non-transparent formats
    if img.mode == "RGBA":
        img.save(path, "WEBP", quality=90)
    else:
        img.save(path, "WEBP", quality=90)
    print(f"  Saved: {path}")


def save_png(img, path):
    """Save image as PNG."""
    img.save(path, "PNG")
    print(f"  Saved: {path}")


def make_square_with_bg(img, bg_color=(255, 255, 255, 255)):
    """Make square image with solid background."""
    square = make_square(img)
    bg = Image.new("RGBA", square.size, bg_color)
    bg.paste(square, mask=square)
    return bg


def main():
    print(f"Loading source logo: {SOURCE}")
    logo = Image.open(SOURCE).convert("RGBA")
    logo_square = make_square(logo)

    print("\n=== Generating mipmap icons ===")
    for folder, size in MIPMAP_SIZES.items():
        folder_path = os.path.join(RES_DIR, folder)
        os.makedirs(folder_path, exist_ok=True)

        # ic_launcher.webp - square with white background
        resized = logo_square.resize((size, size), Image.LANCZOS)
        with_bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
        with_bg.paste(resized, mask=resized)
        save_webp(with_bg, os.path.join(folder_path, "ic_launcher.webp"))

        # ic_launcher_round.webp - circular
        round_icon = make_round(with_bg)
        save_webp(round_icon, os.path.join(folder_path, "ic_launcher_round.webp"))

        # ic_launcher_background.webp - solid white background
        bg = Image.new("RGBA", (size, size), (255, 255, 255, 255))
        save_webp(bg, os.path.join(folder_path, "ic_launcher_background.webp"))

        # ic_launcher_monochrome.webp - simplified version (just resize)
        mono_resized = logo_square.resize((size, size), Image.LANCZOS)
        save_webp(mono_resized, os.path.join(folder_path, "ic_launcher_monochrome.webp"))

    print("\n=== Generating drawable resources ===")
    drawable_path = os.path.join(RES_DIR, "drawable")
    os.makedirs(drawable_path, exist_ok=True)

    # ic_launcher_foreground.png (used for adaptive icon)
    fg = make_foreground(logo_square, 432)
    save_png(fg, os.path.join(drawable_path, "ic_launcher_foreground.png"))

    # logo_apunili.png (app logo used in layouts)
    logo_for_layout = logo_square.resize((512, 512), Image.LANCZOS)
    save_png(logo_for_layout, os.path.join(drawable_path, "logo_apunili.png"))

    # Also create a logo_mival.png for general use
    save_png(logo_for_layout, os.path.join(drawable_path, "logo_mival.png"))

    print("\n=== Done! All icons have been updated. ===")


if __name__ == "__main__":
    main()

