# tests/utils/ocr_helper.py
import io
import os
from typing import Optional, Tuple, List, Dict, Union
import cv2
import numpy as np
from PIL import Image
from rapidocr_onnxruntime import RapidOCR

from tests.utils.logger import logger


class OCRService:
    def __init__(self):
        # 初始化模型（仅在首次加载时初始化一次）
        self.engine = RapidOCR()

    def detect_all(self, image_input: Union[str, bytes, Image.Image, np.ndarray]) -> List[Dict]:
        """
        识别图中所有文本及坐标
        :param image_input: 支持图片路径 (str), 二进制字节 (bytes), PIL.Image, 或 cv2/numpy 数组
        :return: 包含 text, score, bbox, rect, center 的列表
        """
        if isinstance(image_input, bytes):
            image = Image.open(io.BytesIO(image_input))
            img = cv2.cvtColor(np.array(image), cv2.COLOR_RGB2BGR)
        elif isinstance(image_input, str):
            if not os.path.exists(image_input):
                raise FileNotFoundError(f"图片文件不存在: {image_input}")
            img = cv2.imread(image_input)
        elif isinstance(image_input, Image.Image):
            img = cv2.cvtColor(np.array(image_input), cv2.COLOR_RGB2BGR)
        else:
            img = image_input

        result, _ = self.engine(img)
        items = []
        if not result:
            return items

        for item in result:
            # item 格式: [ [[x1, y1], [x2, y2], [x3, y3], [x4, y4]], "文本内容", 置信度 ]
            points = item[0]
            text = item[1]
            score = float(item[2])

            xs = [p[0] for p in points]
            ys = [p[1] for p in points]
            center_x = int(sum(xs) / 4)
            center_y = int(sum(ys) / 4)

            items.append({
                "text": text,
                "score": score,
                "bbox": points,
                "rect": (min(xs), min(ys), max(xs), max(ys)),
                "center": (center_x, center_y)
            })
            logger.debug(f'OCR scan text : {text}')
        return items

    def find_all_text_coords(
            self,
            image_input: Union[str, bytes, Image.Image, np.ndarray],
            target_text: str,
            exact_match: bool = False,
            min_score: float = 0.6,
            min_x: Optional[int] = None,
            max_x: Optional[int] = None,
            min_y: Optional[int] = None,
            max_y: Optional[int] = None,
    ) -> List[Tuple[int, int]]:
        """
        查找所有满足文本和坐标范围过滤条件的结果，返回物理中心点坐标列表 [(x1, y1), ...]
        """
        elements = self.detect_all(image_input)
        matched_coords = []

        for elem in elements:
            if elem["score"] < min_score:
                continue

            matched = (elem["text"] == target_text) if exact_match else (target_text in elem["text"])
            if not matched:
                continue

            cx, cy = elem["center"]

            if min_x is not None and cx < min_x:
                continue
            if max_x is not None and cx > max_x:
                continue
            if min_y is not None and cy < min_y:
                continue
            if max_y is not None and cy > max_y:
                continue

            matched_coords.append((cx, cy))

        return matched_coords

    def find_text_coords(
            self,
            image_input: Union[str, bytes, Image.Image, np.ndarray],
            target_text: str,
            exact_match: bool = False,
            min_score: float = 0.6,
            min_x: Optional[int] = None,
            max_x: Optional[int] = None,
            min_y: Optional[int] = None,
            max_y: Optional[int] = None,
            index: int = 0
    ) -> Optional[Tuple[int, int]]:
        """
        查找指定文本并返回单个中心点物理坐标 (center_x, center_y)
        """
        coords_list = self.find_all_text_coords(
            image_input=image_input,
            target_text=target_text,
            exact_match=exact_match,
            min_score=min_score,
            min_x=min_x,
            max_x=max_x,
            min_y=min_y,
            max_y=max_y
        )

        if not coords_list:
            return None

        try:
            return coords_list[index]
        except IndexError:
            return None


ocr_service = OCRService()