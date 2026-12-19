import json
import unittest
import numpy as np
from skid_analyzer import analyze_rgb_array, calculate_physics_speed, rgb_to_hsv_mask_yellow


class TestSkidAnalyzer(unittest.TestCase):

    def setUp(self):
        # Create a 200x200 RGB synthetic image
        # Background: light gray (200, 200, 200)
        self.img = np.full((200, 200, 3), 200, dtype=np.uint8)

        # Draw a 20x20 pixel yellow calibration card (400 pixels total)
        # RGB for bright yellow: (255, 230, 0)
        self.img[10:30, 10:30] = [255, 230, 0]

        # Draw a simulated dark tire skid mark (20x100 pixels = 2000 pixels)
        # RGB for dark tire mark: (30, 30, 30)
        self.img[50:150, 50:70] = [30, 30, 30]

    def test_yellow_mask_detection(self):
        yellow_mask = rgb_to_hsv_mask_yellow(self.img)
        yellow_pixel_count = int(np.sum(yellow_mask))
        # Expect ~400 pixels for 20x20 box
        self.assertGreaterEqual(yellow_pixel_count, 350)
        self.assertLessEqual(yellow_pixel_count, 450)

    def test_analyze_rgb_array_success(self):
        result = analyze_rgb_array(self.img, tire_width_cm=20.0)
        self.assertTrue(result["success"])
        self.assertIn("skid_length_m", result)
        self.assertIn("skid_area_cm2", result)
        self.assertGreater(result["skid_length_m"], 0)

    def test_invalid_tire_width(self):
        result = analyze_rgb_array(self.img, tire_width_cm=-5.0)
        self.assertFalse(result["success"])
        self.assertIn("error", result)

    def test_missing_yellow_card(self):
        # Image without yellow card
        blank_img = np.full((100, 100, 3), 150, dtype=np.uint8)
        result = analyze_rgb_array(blank_img, tire_width_cm=20.0)
        self.assertFalse(result["success"])
        self.assertIn("calibration card not detected", result["error"])

    def test_calculate_physics_speed_success(self):
        res_json = calculate_physics_speed(skid_length_m=1.0, friction_coefficient=0.75)
        res = json.loads(res_json)
        self.assertTrue(res["success"])
        # v = sqrt(2 * 0.75 * 9.81 * 1.0) * 3.6 = sqrt(14.715) * 3.6 = 3.836 * 3.6 = 13.81 km/h
        self.assertAlmostEqual(res["speed_kmh"], 13.81, delta=0.5)

    def test_calculate_physics_speed_invalid_inputs(self):
        # Negative length
        res_neg = json.loads(calculate_physics_speed(skid_length_m=-1.0, friction_coefficient=0.75))
        self.assertFalse(res_neg["success"])

        # Out of bounds friction coefficient
        res_friction = json.loads(calculate_physics_speed(skid_length_m=10.0, friction_coefficient=2.5))
        self.assertFalse(res_friction["success"])


if __name__ == '__main__':
    unittest.main()
