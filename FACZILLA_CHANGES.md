# FacZilla Custom Changes

This document tracks all custom modifications made to the upstream xiaozhi-esp32-server codebase for the ChatBuddy independent product.

---

## Summary

| File | Change Type | Description |
|------|-------------|-------------|
| `core/providers/asr/openai.py` | Modified | Added `language` parameter support for multilingual ASR |
| `core/providers/asr/opencc_postprocess.py` | Added | OpenCC Simplified-to-Traditional Chinese conversion module |
| `README.md` | Modified | Rebranded as ChatBuddy by FacZilla with attribution |

---

## Detailed Changes

### 1. ASR Language Parameter Support (`openai.py`)

**File**: `main/xiaozhi-server/core/providers/asr/openai.py`

**Change**: Added `language` configuration parameter to support multilingual ASR models (Qwen3-ASR).

**Reason**: Upstream only supported single-language ASR. FacZilla requires:
- Cantonese (zh-HK)
- Mandarin (zh-CN)
- English (en)
- Filipino (fil)
- Indonesian (id)
- Vietnamese (vi)

**Implementation**:
```python
# In __init__
self.language = config.get("language", "auto")

# In speech_to_text
if self.language and self.language != "auto":
    data["language"] = self.language
elif self.language == "auto":
    # Let the model auto-detect language (Qwen3-ASR feature)
    pass
```

**Usage**: Configure in `ai_model_config` table:
```json
{
  "provider": "openai",
  "model_name": "Qwen3-ASR-1.7B",
  "language": "auto"  // or "zh-HK", "en", etc.
}
```

---

### 2. OpenCC Post-Processing Module (`opencc_postprocess.py`)

**File**: `main/xiaozhi-server/core/providers/asr/opencc_postprocess.py` (NEW)

**Change**: Added Simplified-to-Traditional Chinese conversion for ASR output.

**Reason**: Qwen3-ASR models sometimes output Simplified Chinese even for Cantonese/Mandarin audio. FacZilla users expect Traditional Chinese output consistently.

**Key Functions**:
- `convert_s2t(text)`: Convert Simplified to Traditional
- `postprocess_asr_output(text, enable_s2t=True)`: Main post-processing entry point
- `enhance_cantonese(text)`: Optional Cantonese colloquial phrase mapping
- `postprocess_asr_output_cantonese(text)`: Full pipeline (S2T + Cantonese enhancement)

**Dependencies**: Requires `OpenCC` Python package:
```bash
pip install OpenCC
```

**Integration Point**: Call `postprocess_asr_output()` after ASR transcription, before returning to caller.

---

### 3. README Rebranding

**File**: `README.md`

**Change**: Added FacZilla branding section at the top with:
- Product name: ChatBuddy by FacZilla
- Attribution to upstream xiaozhi-esp32-server
- Key features list (multilingual ASR, OpenCC, etc.)
- Original MIT License attribution preserved

---

## Upstream Sync Strategy

To maintain this fork while benefiting from upstream improvements:

1. **Regular merges**: Monthly, check upstream for important fixes:
   ```bash
   git remote add upstream https://github.com/xinnan-tech/xiaozhi-esp32-server.git
   git fetch upstream
   git merge upstream/main
   ```

2. **Conflict resolution**: Custom changes are isolated in:
   - `openai.py` (language parameter)
   - `opencc_postprocess.py` (new file, no conflicts)
   - `README.md` (branding section)

3. **Testing**: After each merge, run ASR tests to verify:
   - Language parameter still works
   - OpenCC conversion still functions
   - No regression in transcription quality

---

## Deployment Notes

### Docker Build

When building Docker images, ensure OpenCC is installed:

```dockerfile
# In Dockerfile-server or requirements.txt
RUN pip install OpenCC
```

### Configuration

Add to your agent configuration:

```yaml
asr:
  provider: openai
  model_name: Qwen3-ASR-1.7B
  language: auto  # or specific language code
```

### Database

Insert model configs into `ai_model_config` table:

```sql
INSERT INTO ai_model_config (provider, model_name, language, ...) 
VALUES ('openai', 'Qwen3-ASR-1.7B', 'auto', ...);
```

---

## License

This fork retains the original MIT License from xiaozhi-esp32-server. See [LICENSE](LICENSE) file.

FacZilla custom changes are also released under MIT License.

---

## Contact

- **Maintainer**: David Ng (david.ng.hk@gmail.com)
- **Organization**: FacZilla
- **Repository**: https://github.com/davidnghk/chatbuddy-faczilla

---

**Last Updated**: 2026-12-21