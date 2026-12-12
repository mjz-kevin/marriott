from PIL import Image, ImageChops, ImageDraw
from pathlib import Path
import numpy as np


class ImageComparator:
    """图片比对器，支持像素级对比和 SSIM。"""

    def __init__(
            self,
            baseline_dir: str = "baselines",
            output_dir: str = "output/visual_diffs",
            threshold: float = 0.98,  # 相似度低于此值则判定为失败
    ):
        self.baseline_dir = Path(baseline_dir)
        self.output_dir = Path(output_dir)
        self.threshold = threshold
        self.baseline_dir.mkdir(parents=True, exist_ok=True)
        self.output_dir.mkdir(parents=True, exist_ok=True)

    def compare(self, name: str, actual_image: Image.Image) -> dict:
        """
        比对图片。
        - 如果 baseline 不存在 → 自动保存为 baseline，跳过比对
        - 如果存在 → 计算相似度，生成 diff 图

        Returns:
            {"passed": bool, "similarity": float, "diff_path": str|None, "message": str}
        """
        baseline_path = self.baseline_dir / f"{name}.png"

        # 首次运行：保存 baseline
        if not baseline_path.exists():
            actual_image.save(baseline_path)
            return {
                "passed": True,
                "similarity": 1.0,
                "baseline_image": None,
                "diff_path": None,
                "message": f"Baseline created: {baseline_path}",
            }

        # 加载 baseline
        baseline = Image.open(baseline_path)

        # 尺寸不一致直接 fail
        if actual_image.size != baseline.size:
            return {
                "passed": False,
                "similarity": 0.0,
                "baseline_image": baseline,
                "diff_path": None,
                "message": f"Size mismatch: baseline={baseline.size}, actual={actual_image.size}",
            }

        # 计算相似度
        similarity = self._calculate_similarity(baseline, actual_image)
        passed = similarity >= self.threshold

        # 生成 diff 图
        diff_path = None
        if not passed:
            diff_path = self._generate_diff(name, baseline, actual_image)

        return {
            "passed": passed,
            "similarity": round(similarity, 4),
            "baseline_image": baseline,
            "diff_path": str(diff_path) if diff_path else None,
            "message": f"Similarity: {similarity:.2%} (threshold: {self.threshold:.2%})",
        }

    def _calculate_similarity(self, img1: Image.Image, img2: Image.Image) -> float:
        """像素级相似度计算（归一化）。"""
        arr1 = np.array(img1.convert("RGB"), dtype=np.float32)
        arr2 = np.array(img2.convert("RGB"), dtype=np.float32)
        mse = np.mean((arr1 - arr2) ** 2)
        # MSE 转相似度（0~1），255^2 是最大可能差异
        similarity = 1.0 - (mse / (255.0 ** 2))
        return similarity

    def _generate_diff(self, name: str, baseline: Image.Image, actual: Image.Image) -> Path:
        """生成三栏对比图：baseline | actual | diff"""
        diff = ImageChops.difference(baseline.convert("RGB"), actual.convert("RGB"))
        # 放大差异便于观察
        diff = diff.point(lambda x: min(x * 3, 255))

        # 拼接三栏图
        width, height = baseline.size
        combined = Image.new("RGB", (width * 3, height))
        combined.paste(baseline.convert("RGB"), (0, 0))
        combined.paste(actual.convert("RGB"), (width, 0))
        combined.paste(diff, (width * 2, 0))

        # 加标签
        draw = ImageDraw.Draw(combined)
        draw.text((10, 10), "BASELINE", fill="green")
        draw.text((width + 10, 10), "ACTUAL", fill="blue")
        draw.text((width * 2 + 10, 10), "DIFF", fill="red")

        output_path = self.output_dir / f"{name}_diff.png"
        combined.save(output_path)
        return output_path


if __name__ == '__main__':
    baseline = Image.open("/Users/jzhan720/Downloads/element-00000000-0000-00c7-0000-13c5000007432.png")
    actual_image = Image.open("/Users/jzhan720/Downloads/element-00000000-0000-00c7-0000-13c500000743.png")
    similarity = ImageComparator()._calculate_similarity(baseline, actual_image)
    print(similarity)
