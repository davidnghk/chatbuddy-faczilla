"""
FacZilla OpenCC Simplified-to-Traditional Chinese conversion module.

This module provides post-processing for ASR output to ensure consistent
Traditional Chinese output for Cantonese and Mandarin users.
"""

import opencc
from typing import Optional

# Global converter instance (thread-safe, reusable)
_s2t_converter: Optional[opencc.OpenCC] = None


def get_s2t_converter() -> opencc.OpenCC:
    """Get or initialize the Simplified-to-Traditional converter."""
    global _s2t_converter
    if _s2t_converter is None:
        _s2t_converter = opencc.OpenCC('s2t.json')
    return _s2t_converter


def convert_s2t(text: str) -> str:
    """
    Convert Simplified Chinese to Traditional Chinese.
    
    Args:
        text: Input text (may contain Simplified Chinese)
        
    Returns:
        Text with Simplified Chinese converted to Traditional
        
    Example:
        >>> convert_s2t("你好，我想查询火警系统的报价。")
        '你好，我想查詢火警系統的報價。'
    """
    if not text:
        return text
    
    converter = get_s2t_converter()
    return converter.convert(text)


def postprocess_asr_output(text: str, enable_s2t: bool = True) -> str:
    """
    Post-process ASR output with optional Simplified-to-Traditional conversion.
    
    This is the main entry point for ASR output post-processing.
    It can be extended in the future for other post-processing steps
    (e.g., punctuation normalization, Cantonese phrase enhancement).
    
    Args:
        text: Raw ASR output text
        enable_s2t: Whether to enable Simplified-to-Traditional conversion
        
    Returns:
        Post-processed text
    """
    if not text:
        return text
    
    result = text
    
    if enable_s2t:
        result = convert_s2t(result)
    
    # Future extensions:
    # - Cantonese colloquial phrase mapping (多少→幾多, 什麼→乜嘢)
    # - Punctuation normalization
    # - Number formatting
    
    return result


# Cantonese colloquial phrase mappings (optional enhancement)
CANTONESE_PHRASE_MAP = {
    "多少": "幾多",
    "什麼": "乜嘢",
    "怎麼": "點",
    "這樣": "咁樣",
    "那裏": "嗰度",
    "今天": "今日",
    "昨天": "琴日",
    "明天": "聽日",
    "昨天": "昨日",
}


def enhance_cantonese(text: str) -> str:
    """
    Optional: Enhance Cantonese output with colloquial phrases.
    
    This is an optional enhancement that maps Standard Chinese phrases
    to their Cantonese colloquial equivalents.
    
    Args:
        text: Input text (should already be Traditional Chinese)
        
    Returns:
        Text with Cantonese colloquial phrases applied
    """
    if not text:
        return text
    
    result = text
    for standard, cantonese in CANTONESE_PHRASE_MAP.items():
        result = result.replace(standard, cantonese)
    
    return result


def postprocess_asr_output_cantonese(text: str) -> str:
    """
    Full post-processing pipeline for Cantonese ASR output.
    
    This combines S2T conversion with optional Cantonese enhancement.
    
    Args:
        text: Raw ASR output text
        
    Returns:
        Fully post-processed text (Traditional Chinese + Cantonese phrases)
    """
    # First convert to Traditional Chinese
    result = convert_s2t(text)
    
    # Then apply Cantonese colloquial phrases
    result = enhance_cantonese(result)
    
    return result