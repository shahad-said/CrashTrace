import io
import json
import math
import numpy as np
from PIL import Image

REFERENCE_CARD_AREA_CM2 = 400.0  # 20 cm x 20 cm
GRAVITY = 9.81  # m/s^2


def rgb_to_hsv_mask_yellow(rgb_array: np.ndarray) -> np.ndarray:
    """
    Converts an RGB uint8 array (H, W, 3) to HSV using pure NumPy
    and returns a boolean mask isolating the 20x20 cm yellow calibration card.
    """
    arr = rgb_array.astype(np.float32) / 255.0
    r, g, b = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2]

    c_max = np.max(arr, axis=2)
    c_min = np.min(arr, axis=2)
    delta = c_max - c_min

    # Hue calculation (0 to 360 degrees)
    hue = np.zeros_like(c_max)
    mask_delta = delta > 1e-5

    idx_r = mask_delta & (c_max == r)
    idx_g = mask_delta & (c_max == g)
    idx_b = mask_delta & (c_max == b)

    hue[idx_r] = (60.0 * (((g[idx_r] - b[idx_r]) / delta[idx_r]) % 6.0))
    hue[idx_g] = (60.0 * (((b[idx_g] - r[idx_g]) / delta[idx_g]) + 2.0))
    hue[idx_b] = (60.0 * (((r[idx_b] - g[idx_b]) / delta[idx_b]) + 4.0))

    # Saturation & Value
    sat = np.where(c_max > 1e-5, delta / c_max, 0.0)
    val = c_max

    # Yellow color range in HSV (tuned for indoor & outdoor lighting)
    yellow_mask = (hue >= 32.0) & (hue <= 72.0) & (sat >= 0.35) & (val >= 0.40)
    return yellow_mask


def analyze_rgb_array(
        rgb_array: np.ndarray,
        tire_width_cm: float = 20.0,
        dark_threshold: float = 85.0
) -> dict:
    """
    Core NumPy analysis function:
1. Detects yellow 20x20 cm calibration card -> computes cm^2/pixel scale.
2. Applies grayscale threshold mask -> isolates dark skid mark pixels.
3. Computes skid area (cm^2), skid length d (m), and builds visual mask array.
    """
    if tire_width_cm <= 0:
        return {"success": False, "error": "Tire width must be greater than zero."}

    yellow_mask = rgb_to_hsv_mask_yellow(rgb_array)
    yellow_pixels = int(np.sum(yellow_mask))

    if yellow_pixels < 50:
        return {
            "success": False,
            "error": "Yellow 20x20 cm calibration card not detected. Ensure the full yellow card is clearly visible."
        }

    # Grayscale conversion: Y = 0.299 R + 0.587 G + 0.114 B
    gray = (
            0.299 * rgb_array[:, :, 0].astype(np.float32)
            + 0.587 * rgb_array[:, :, 1].astype(np.float32)
            + 0.114 * rgb_array[:, :, 2].astype(np.float32)
    )

    # Dark skid mark pixels (excluding yellow calibration card pixels)
    skid_mask = (gray < dark_threshold) & (~yellow_mask)
    skid_pixels = int(np.sum(skid_mask))

    if skid_pixels < 20:
        return {
            "success": False,
            "error": "No dark tire skid mark detected. Adjust lighting or camera framing."
        }

    # Calibration & Physical Measurements
    scale_cm2_per_px = REFERENCE_CARD_AREA_CM2 / float(yellow_pixels)
    pixels_per_cm = math.sqrt(float(yellow_pixels) / REFERENCE_CARD_AREA_CM2)
    skid_area_cm2 = float(skid_pixels) * scale_cm2_per_px
    skid_length_m = skid_area_cm2 / (float(tire_width_cm) * 100.0)

    # Generate color-coded binary segmentation preview:
    # Background = dark slate (30, 30, 35), Yellow Card = bright yellow (255, 220, 0), Skid Mark = white (255, 255, 255)
    h, w, _ = rgb_array.shape
    mask_vis = np.zeros((h, w, 3), dtype=np.uint8)
    mask_vis[:, :] = [30, 30, 35]
    mask_vis[yellow_mask] = [255, 220, 0]
    mask_vis[skid_mask] = [255, 255, 255]

    return {
        "success": True,
        "yellow_pixels": yellow_pixels,
        "skid_pixels": skid_pixels,
        "scale_cm2_per_px": round(scale_cm2_per_px, 6),
        "pixels_per_cm": round(pixels_per_cm, 2),
        "skid_area_cm2": round(skid_area_cm2, 2),
        "skid_length_m": round(skid_length_m, 3),
        "mask_vis": mask_vis
    }


def analyze_skid_image(
        image_bytes,
        tire_width_cm: float = 20.0,
        dark_threshold: float = 85.0
) -> str:
    """
    Entry point called from Kotlin via Chaquopy.
    Accepts image byte array, tire width (cm), and dark threshold,
    returns JSON string with metrics and PNG mask bytes list.
    """
    try:
        raw_bytes = bytes(image_bytes)
        pil_img = Image.open(io.BytesIO(raw_bytes)).convert("RGB")
        rgb_array = np.array(pil_img, dtype=np.uint8)

        result = analyze_rgb_array(rgb_array, float(tire_width_cm), float(dark_threshold))
        if not result.get("success", False):
            return json.dumps(result)

        mask_vis = result.pop("mask_vis")
        out_img = Image.fromarray(mask_vis, mode="RGB")
        buf = io.BytesIO()
        out_img.save(buf, format="PNG")
        result["mask_png_bytes"] = list(buf.getvalue())

        return json.dumps(result)
    except Exception as e:
        return json.dumps({"success": False, "error": f"Image processing error: {str(e)}"})


def calculate_physics_speed(skid_length_m: float, friction_coefficient: float) -> str:
    """
    Computes minimum pre-braking speed v = sqrt(2 * mu * g * d) in m/s and km/h.
    """
    try:
        d = float(skid_length_m)
        mu = float(friction_coefficient)
        if d <= 0:
            return json.dumps({"success": False, "error": "Skid length must be positive."})
        if not (0.10 <= mu <= 1.20):
            return json.dumps({"success": False, "error": "Friction coefficient must be between 0.10 and 1.20."})

        v_ms = math.sqrt(2.0 * mu * GRAVITY * d)
        v_kmh = v_ms * 3.6
        return json.dumps({
            "success": True,
            "speed_ms": round(v_ms, 2),
            "speed_kmh": round(v_kmh, 2)
        })
    except Exception as e:
        return json.dumps({"success": False, "error": str(e)})