# Announcing ChatBuddy by FacZilla — Independent AI Voice Assistant Platform

*Published: December 21, 2026*

---

We're excited to announce **ChatBuddy by FacZilla**, an independent AI voice assistant platform built on open-source technology and enhanced with FacZilla's multilingual expertise.

## What is ChatBuddy?

ChatBuddy is a complete voice assistant solution that supports:

- **🌐 Six Languages**: Cantonese, Mandarin, English, Filipino, Indonesian, and Vietnamese
- **🔄 Code-Switching**: Seamlessly handles mixed-language conversations (e.g., "我想查询火警系统的报价" + "What's the price?")
- **🈶 Smart Character Conversion**: Automatic Simplified-to-Traditional Chinese conversion using OpenCC
- **⚡ Low-Latency Response**: Optimized for real-time voice response systems (IVRS)

## Open Source Foundation

ChatBuddy is built on the excellent [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server) project (MIT License) by Professor Siyuan Liu's Team at South China University of Technology. We're grateful to the open-source community for this foundation.

### FacZilla Enhancements

We've added significant improvements on top of the upstream project:

1. **Multilingual ASR Support**
   - Integrated Qwen3-ASR models (1.7B and 0.6B variants)
   - Language parameter support for explicit language selection
   - Automatic language detection

2. **OpenCC Integration**
   - Automatic Simplified-to-Traditional Chinese conversion
   - Post-processing module for ASR output
   - Configurable conversion rules

3. **Code-Switching Optimization**
   - Tested with 7 different language combinations
   - Average CER (Character Error Rate): 3.0% for 1.7B model
   - Handles natural mixed-language conversations

## Performance Benchmarks

| Test Scenario | Model | Avg CER | Notes |
|---------------|-------|---------|-------|
| Cantonese + English | Qwen3-ASR-1.7B | 3.0% | Excellent code-switching |
| Mandarin + English | Qwen3-ASR-1.7B | 2.8% | High accuracy |
| Cantonese only | Qwen3-ASR-1.7B | 2.1% | Native-level accuracy |
| Low-latency IVRS | Qwen3-ASR-0.6B | 7.9% | Faster, slightly less accurate |

## Quick Start

```bash
git clone https://github.com/davidnghk/chatbuddy-faczilla.git
cd chatbuddy-faczilla
docker compose up -d
```

Access the services:
- API Server: http://localhost:8000
- Web Interface: http://localhost:8002
- Admin Panel: http://localhost:8003

## Use Cases

### 1. Multilingual Customer Service
Perfect for businesses serving diverse linguistic communities in Hong Kong and Southeast Asia.

### 2. Smart Home Voice Assistants
Deploy on ESP32 devices for multilingual smart home control.

### 3. IVRS (Interactive Voice Response)
Low-latency voice response systems for hotline and customer service.

### 4. Language Learning Tools
Help users practice pronunciation in multiple languages.

## Technical Architecture

```
┌─────────────────┐
│   ESP32 Device  │
└────────┬────────┘
         │ MQTT/WebSocket
         ▼
┌─────────────────┐
│  ChatBuddy API  │
│   (Port 8000)   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  ASR/TTS/LLM    │
│   Providers     │
└─────────────────┘
```

## Deployment Options

### Docker Compose (Recommended)
```bash
cd main/xiaozhi-server
docker compose up -d
```

### Kubernetes
```bash
kubectl apply -f k8s/ -n chatbuddy
```

### Local Development
```bash
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt
python app.py
```

## Roadmap

### Q1 2027
- [ ] Additional language support (Thai, Malay)
- [ ] Voice activity detection improvements
- [ ] Enhanced noise cancellation

### Q2 2027
- [ ] Real-time translation features
- [ ] Voice cloning for personalized responses
- [ ] Mobile app integration

## Community and Support

- **GitHub**: https://github.com/davidnghk/chatbuddy-faczilla
- **Issues**: https://github.com/davidnghk/chatbuddy-faczilla/issues
- **Maintainer**: David Ng (david.ng.hk@gmail.com)
- **Organization**: FacZilla

## License

ChatBuddy is licensed under the MIT License. The upstream project (xiaozhi-esp32-server) is also MIT licensed.

## Acknowledgments

- **Original Project**: [xiaozhi-esp32-server](https://github.com/xinnan-tech/xiaozhi-esp32-server) by Professor Siyuan Liu's Team
- **ASR Models**: Qwen3-ASR by Alibaba Cloud
- **Character Conversion**: OpenCC by BYVoid

---

**ChatBuddy by FacZilla** — Breaking language barriers, one conversation at a time.

*For more information, visit our [GitHub repository](https://github.com/davidnghk/chatbuddy-faczilla) or contact us at david.ng.hk@gmail.com.*